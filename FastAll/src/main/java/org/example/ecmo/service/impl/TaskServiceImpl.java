package org.example.ecmo.service.impl;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.ecmo.entity.FileImport;
import org.example.ecmo.entity.Task;
import org.example.ecmo.entity.TaskStatus;
import org.example.ecmo.exception.BusinessException;
import org.example.ecmo.mapper.TaskMapper;
import org.example.ecmo.service.TaskService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    private final TaskMapper taskMapper;
    @Override
    public Page<Task> listTasks(int page, int pageSize, TaskStatus status, String keyword) {
        LambdaQueryWrapper<Task> warpper  = Wrappers.<Task>lambdaQuery();
        /*状态筛选*/
        if(status!=null)
        {
            warpper.eq(Task::getStatus,status);
        }
        /*任务名称模糊搜索*/
        if (keyword != null && !keyword.isBlank()) {
            warpper.like(Task::getName, keyword);
        }
        warpper.orderByDesc(Task::getCreatedAt);
        Page<Task> listParam = new Page<>(page,pageSize);
        return taskMapper.selectPage(listParam,warpper);
    }

    @Override
    public Task getDetail(Long taskId) {
        LambdaQueryWrapper<Task> wrapper = Wrappers.<Task>lambdaQuery();
        wrapper.eq(Task::getId,taskId);
        Task task = taskMapper.selectOne(wrapper);
        return task;
    }

    @Override
    public void restartTask(Long taskId) {
        if(taskMapper.selectById(taskId)==null)
        {
            throw new RuntimeException("任务不存在:"+taskId);
        }
        LambdaUpdateWrapper<Task> wrapper = Wrappers.<Task>lambdaUpdate();
        wrapper.eq(Task::getId, taskId)
                .set(Task::getStatus, TaskStatus.WAITING)
                .set(Task::getProgress, 0)
                .set(Task::getTotalCount, 0)
                .set(Task::getSuccessCount, 0)
                .set(Task::getFailCount, 0)
                .set(Task::getErrorMessage, null)
                .set(Task::getRetryCount, 0)
                .set(Task::getNextRetryAt, null)
                .set(Task::getCompletedAt, null)
                .set(Task::getUpdatedAt, LocalDateTime.now());
        taskMapper.update(null, wrapper);
        log.info("任务已重新开始，任务ID：{}", taskId);
    }

    @Override
    public void resumeTask(Long taskId) {
        if(taskMapper.selectById(taskId)==null)
        {
            throw new RuntimeException("任务不存在:"+taskId);
        }
        if (taskMapper.selectById(taskId).getStatus() != TaskStatus.PAUSED) {
            throw new IllegalStateException("任务状态不是暂停，无法继续");
        }
        LambdaUpdateWrapper<Task> wrapper = Wrappers.<Task>lambdaUpdate();
        wrapper.eq(Task::getId, taskId)
                .eq(Task::getStatus,TaskStatus.PAUSED)
                .set(Task::getStatus, TaskStatus.RUNNING)
                .set(Task::getUpdatedAt, LocalDateTime.now());
        taskMapper.update(null, wrapper);
        log.info("任务已继续执行，任务ID：{}", taskId);
    }

    @Override
    public void pauseTask(Long taskId) {
        if(taskMapper.selectById(taskId)==null)
            throw new RuntimeException("任务不存在:"+taskId);
        LambdaUpdateWrapper<Task> wrapper = Wrappers.<Task>lambdaUpdate();
        wrapper.eq(Task::getId,taskId)
                .eq(Task::getStatus,TaskStatus.RUNNING)
                .set(Task::getStatus,TaskStatus.PAUSED);
        int row = taskMapper.update(null, wrapper);
        if(row == 0)
            throw new IllegalStateException("只有运行中的任务才能暂停");
        log.info("任务已暂停执行，任务ID:{}",taskId);
    }

    @Override
    public void stopTask(Long taskId) {
        if(taskMapper.selectById(taskId)==null)
            throw new RuntimeException("任务不存在:"+taskId);
        LambdaUpdateWrapper<Task> wrapper = Wrappers.<Task>lambdaUpdate();
        wrapper.eq(Task::getId,taskId)
                .eq(Task::getStatus,TaskStatus.RUNNING)
                .set(Task::getStatus,TaskStatus.STOPPED);
        int row = taskMapper.update(null, wrapper);
        if(row == 0)
            throw new IllegalStateException("只有运行中的任务才能暂停");
        log.info("任务已停止执行，任务ID:{}",taskId);
    }

    @Override
    public void deleteTask(Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在：" + taskId);
        }
        if (task.getStatus() == TaskStatus.RUNNING || task.getStatus() == TaskStatus.WAITING) {
            throw new IllegalStateException("任务正在执行或排队中，无法删除");
        }

        int rows = taskMapper.deleteById(taskId);
        if (rows == 0) {
            throw new RuntimeException("删除失败，请重试");
        }
        log.info("任务已删除，任务ID：{}", taskId);
    }

    @Override
    public Task installTask(FileImport fileImport) {
        /**
         * 校验导入文件参数
         */
        if (fileImport == null) {
            throw new IllegalArgumentException("导入参数不能为空");
        }
        String filePath = fileImport.getPath();
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("文件路径不能为空");
        }
        String tableName = fileImport.getTableName();
        if (tableName == null || tableName.isBlank()) {
            throw new IllegalArgumentException("目标表名不能为空");
        }
        String taskName = fileImport.getTaskName();
        if(taskName ==null || taskName.isBlank()){
            throw new IllegalArgumentException("任务名不能为空");
        }
        /**
         * 去重查询
         * */
        LambdaQueryWrapper<Task> wrapper  = Wrappers.<Task>lambdaQuery()
                .eq(Task::getName,fileImport.getTaskName())
                .apply("JSON_EXTRACT(import_config,'$.filePath')={0}",filePath)
                .apply("JSON_EXTRACT(import_config,'$.tableName')={0}",tableName)
                .in(Task::getStatus,TaskStatus.WAITING, TaskStatus.RUNNING, TaskStatus.PAUSED);
        Long existCount  = taskMapper.selectCount(wrapper);
        if(existCount>0)
        {
            throw new IllegalArgumentException("该任务名已存在未完成的任务，请先处理或删除旧任务");
        }

        /**
         * 构建任务实体类
         * */
        Task task = new Task();
        task.setName(fileImport.getTaskName());
        Map<String,Object> importConfig = new HashMap<>();
        importConfig.put("filePath",filePath);
        importConfig.put("tableName",tableName);
        importConfig.put("count",fileImport.getCount());
        task.setImportConfig(importConfig);

        // 处理字段映射 (TaskServiceImpl.java 中替换原来出错的行)
        Object rawMappings = fileImport.getColumnMapping();   // 前端传来的数据
        List<Map<String, Object>> standardMappings;

        if (rawMappings instanceof Map) {
            standardMappings = new ArrayList<>();
            // 对象格式 {"excelField": "tableField", ...}
            Map<String, Object> map = (Map<String, Object>) rawMappings;
            map.forEach((excelField, tableField) -> {
                Map<String, Object> item = new HashMap<>();
                item.put("excelField", excelField);
                item.put("tableField", tableField);
                item.put("isRelation", false);
                standardMappings.add(item);
            });
        } else if (rawMappings instanceof List) {
            // 数组格式（文档标准）
            standardMappings = (List<Map<String, Object>>) rawMappings;
        } else {
            standardMappings = new ArrayList<>();
            if (rawMappings != null) {
                throw new IllegalArgumentException("columnMapping 格式不合法");
            }
        }

        task.setFieldMappings(standardMappings);

        task.setStatus(TaskStatus.WAITING);
        task.setProgress(0);
        task.setTotalCount(fileImport.getCount()!=null? fileImport.getCount() : 0);
        task.setSuccessCount(0);
        task.setFailCount(0);
        task.setRetryCount(0);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        try{
            task.setCreatedBy(StpUtil.getLoginIdAsString());
        }catch (NotLoginException e){
            throw new RuntimeException("用户未登录，无法创建任务");
        }

       /**
        * 插入数据库异常处理
        * */
        try {
            taskMapper.insert(task);
        } catch (DuplicateKeyException e) {
            log.error("任务ID重复插入，任务ID：{}", task.getId(), e);
            throw new BusinessException("任务ID冲突，请重试");
        } catch (DataIntegrityViolationException e) {
            log.error("数据完整性异常（可能JSON格式错误或非空字段缺失）：{}", e.getMessage(), e);
            throw new BusinessException("导入配置数据不合法，请检查");
        } catch (Exception e) {
            log.error("任务创建异常：{}", e.getMessage(), e);
            throw new BusinessException("任务创建失败，系统错误");
        }
        log.info("任务创建成功，ID: {}，文件: {}", task.getId(), filePath);
        return task;
    }
}

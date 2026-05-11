package org.example.ecmo.scheduler;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.example.ecmo.entity.Task;
import org.example.ecmo.entity.TaskStatus;
import org.example.ecmo.mapper.TaskMapper;
import org.example.ecmo.service.TaskExecutorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.Executor;

@Slf4j
@Component
public class TaskScanScheduler {
    private final TaskMapper taskListMapper;
    private final TaskExecutorService taskExecutorService;
    private final Executor executor;

    @Autowired
    public TaskScanScheduler(TaskMapper taskListMapper,
                            TaskExecutorService taskExecutorService,
                            @Qualifier("importTaskExecutor") Executor executor) {
        this.taskListMapper = taskListMapper;
        this.taskExecutorService = taskExecutorService;
        this.executor = executor;
    }

    /**
     * 每 5 秒扫描一次等待状态任务，发现就去加入执行队列
     */
    @Scheduled(fixedDelay = 5000)
    public void scanAndSubmit(){
        log.info("定时任务扫描");
        try{
            LambdaQueryWrapper<Task>  wrapper = Wrappers.<Task>lambdaQuery();
            wrapper.eq(Task::getStatus, TaskStatus.WAITING)
                    .orderByAsc(Task::getCreatedAt)
                    .last("LIMIT 5");
            List<Task> taskList  = taskListMapper.selectList(wrapper);
            for(Task task:taskList){
                boolean locked = updateStatusToRunning(task.getId());
                if(locked){
                    executor.execute(()->{
                        try{
                            taskExecutorService.executeImport(task.getId());
                        }catch (Exception e){
                            log.error("异步执行任务失败，任务ID：{}", task.getId(), e);
                        }
                    });
                    log.info("任务 {} 已提交到线程池", task.getId());
                }else {
                    log.debug("任务 {} 已被其他线程抢占，跳过", task.getId());
                }
            }
        }catch (Exception e) {
            log.error("扫描待执行任务异常", e);
        }
    }

    /**
     * 原子更新状态为 RUNNING（乐观锁）
     */
    private boolean updateStatusToRunning(Long taskId){
        LambdaUpdateWrapper<Task> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Task::getId,taskId)
                .eq(Task::getStatus,TaskStatus.WAITING)
                .set(Task::getStatus,TaskStatus.RUNNING);
        return taskListMapper.update(null,updateWrapper)>0;
    }
}
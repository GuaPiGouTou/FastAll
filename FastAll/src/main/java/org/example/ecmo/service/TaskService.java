package org.example.ecmo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ecmo.entity.FileImport;
import org.example.ecmo.entity.Task;
import org.example.ecmo.entity.TaskStatus;

public interface TaskService {

    /**
     * 分页查询任务列表
     *
     * @param page     当前页码
     * @param pageSize 每页记录数
     * @param status   任务状态（可选）
     * @param keyword  搜索关键词（任务名称）（可选）
     * @return 分页结果
     */
    Page<Task> listTasks(int page, int pageSize, TaskStatus status, String keyword);

    /**
     * 获取任务详情
     *
     * @param taskId 任务ID
     * @return 任务实体
     */
    Task getDetail(Long taskId);

    /**
     * 重新开始任务（将状态置为 waiting，重置统计字段）
     *
     * @param taskId 任务ID
     */
    void restartTask(Long taskId);

    /**
     * 继续暂停的任务（将状态置为 running）
     *
     * @param taskId 任务ID
     */
    void resumeTask(Long taskId);

    /**
     * 暂停运行中的任务
     *
     * @param taskId 任务ID
     */
    void pauseTask(Long taskId);

    /**
     * 停止任务
     *
     * @param taskId 任务ID
     */
    void stopTask(Long taskId);

    /**
     * 删除任务
     *
     * @param taskId 任务ID
     */
    void deleteTask(Long taskId);
    /**
     * 新增任务
     * */
    Task installTask(FileImport fileImport);
}

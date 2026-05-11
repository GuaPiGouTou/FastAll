package org.example.ecmo.service;

public interface TaskExecutorService {
    /**
     * 根据任务ID执行导入（异步调用）
     */
    void executeImport(Long taskId);
}

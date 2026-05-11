package org.example.ecmo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.util.Json;
import org.example.ecmo.config.JsonResult;
import org.example.ecmo.entity.FileImport;
import org.example.ecmo.entity.Task;
import org.example.ecmo.entity.TaskStatus;
import org.example.ecmo.service.impl.TaskServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/task")
public class TaskController {
    @Autowired
    private TaskServiceImpl taskService;
    @GetMapping("/list")
    public JsonResult<Page<Task>> getTask(@RequestParam("page") Integer page,
                                              @RequestParam("pageSize") Integer pageSize,
                                              @RequestParam(value = "status",required = false) TaskStatus status,
                                              @RequestParam(value = "keyword",required = false) String keyword){
        Page<Task> taskPage = taskService.listTasks(page, pageSize, status, keyword);
        return new JsonResult<>(taskPage);
    }
    @PostMapping("/install")
    public JsonResult<Task> insertTask(@RequestBody FileImport fileImport){
        Task task = taskService.installTask(fileImport);
        return  new JsonResult<>(task);
    }

    @GetMapping("/detail/{taskId}")
    public JsonResult<Task> detailTask(@PathVariable("taskId") Long taskId){
        Task detail = taskService.getDetail(taskId);
        return new JsonResult<>(detail);
    }
    @PostMapping("/restart/{taskId}")
    public JsonResult<String> restartTask(@PathVariable("taskId") Long taskId) {
        taskService.restartTask(taskId);
        return new JsonResult<>("任务已重新开始");
    }
    @PostMapping("/resume/{taskId}")
    public JsonResult<String> resumeTask(@PathVariable("taskId") Long taskId) {
        taskService.resumeTask(taskId);
        return new JsonResult<>("任务已继续执行");
    }
    @PostMapping("/api/task/pause/{taskId}")
    public JsonResult<String> pauseTask(@PathVariable("taskId") Long taskId) {
        taskService.pauseTask(taskId);
        return new JsonResult<>("任务已暂停执行");
    }
    @PostMapping("/api/task/stop/{taskId}")
    public JsonResult<String> stopTask(@PathVariable("taskId") Long taskId) {
        taskService.stopTask(taskId);
        return new JsonResult<>("任务已停止执行");
    }
    @DeleteMapping("/api/task/delete/{taskId}")
    public JsonResult<String> deleteTask(@PathVariable("taskId") Long taskId) {
        taskService.deleteTask(taskId);
        return new JsonResult<>("任务已成功删除");
    }


}

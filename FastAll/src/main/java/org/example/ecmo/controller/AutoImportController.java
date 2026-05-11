package org.example.ecmo.controller;

import io.micrometer.core.instrument.step.StepCounter;
import io.swagger.models.auth.In;
import io.swagger.util.Json;
import kotlin.Result;
import org.apache.ibatis.annotations.Param;
import org.example.ecmo.config.AutoImportConfig;
import org.example.ecmo.config.JsonResult;
import org.example.ecmo.entity.FileImport;
import org.example.ecmo.utils.AutoImportUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auto-import")
public class AutoImportController {
    @Autowired
    AutoImportUtils autoImportUtils;
    @Autowired
    AutoImportConfig config;
    /**
     * 获取read目录下的Excel文件列表
     */
    @GetMapping("/files")
    public JsonResult<List<String>> listFiles() {
        System.out.println(config.getDirectoryPath().toString()+config.getWhitelist());
        List<String> filesName= autoImportUtils.getFiles(config.getDirectoryPath(), config.getWhitelist());

        return new JsonResult<>(filesName);
    }
    /**
     * 获取指定Excel文件表头
     */
    @GetMapping("/file-head")
    public  JsonResult<List<String>> fileHead(@RequestParam("path") String path){
        List<String> heads = autoImportUtils.getHead(path);
        return new JsonResult<>(heads);
    }
    /**
     * 获取指定Excel文件表头
     */
    @GetMapping("/file-data")
    public JsonResult< List<Map<String,String>> > fileData(@RequestParam("path") String path){
        List<Map<String,String>> data = autoImportUtils.getData(path);
        return new JsonResult<>(data);
    }
    /**
     *  导入Excel数据到数据库
     *  传入excel文件路径，excel表头和数据表字段一一对应的，导入数量
     * */
    @PostMapping("/file-import")
    public JsonResult<Integer> fileImport(@RequestBody FileImport fileImport){
        return new JsonResult<>();
    }


}

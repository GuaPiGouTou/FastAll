package org.example.ecmo.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.util.Json;
import lombok.RequiredArgsConstructor;
import org.example.ecmo.config.JsonResult;
import org.example.ecmo.dto.AppCreateVO;
import org.example.ecmo.dto.AppTokenRequest;
import org.example.ecmo.dto.AppTokenResponse;
import org.example.ecmo.entity.SysApp;
import org.example.ecmo.service.SysAppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 应用管理接口
 */
@RestController
@RequestMapping("/api/app")
@RequiredArgsConstructor
public class SysAppController {
    private final SysAppService service;
    @PostMapping
    public JsonResult<AppCreateVO> newApp(@RequestBody SysApp sysApp){
        return new JsonResult<>(service.newApp(sysApp));
    }
    @GetMapping
    public JsonResult<Page<SysApp>> getApps(@RequestParam(value = "pageNum", defaultValue = "1") Long pageNum,
                                            @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize,
                                            @RequestParam(value = "keyword", defaultValue = "") String keyword,
                                            @RequestParam(value = "status", required = false) Long status){
        return new JsonResult<>(service.getApps(pageNum,pageSize,keyword,status));
    }
    @GetMapping("/{id}")
    public JsonResult<SysApp> getAppDetail(@PathVariable("id") Long id){
        return  new JsonResult<>(service.getAppDetail(id));
    }
    @PutMapping
    public JsonResult<String> editApp(@RequestBody SysApp sysApp){
        return new JsonResult<>(service.editAppDetail(sysApp));
    }
    @DeleteMapping("/{id}")
    public JsonResult<String> deleteApp(@PathVariable("id") Long id){
        return new JsonResult<>(service.deleteApp(id));
    }

    /**
     * 获取应用访问凭证
     */
    @PostMapping("/token")
    public JsonResult<AppTokenResponse> getAppToken(@Valid @RequestBody AppTokenRequest request) {
        AppTokenResponse response = service.getAppToken(request.getAppKey(), request.getAppSecret());
        return new JsonResult<>(response);
    }
}

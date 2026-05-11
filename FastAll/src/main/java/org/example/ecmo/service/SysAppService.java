package org.example.ecmo.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ecmo.dto.AppCreateVO;
import org.example.ecmo.dto.AppTokenResponse;
import org.example.ecmo.entity.SysApp;
import org.springframework.web.bind.annotation.RequestParam;

public interface SysAppService {
    Page<SysApp> getApps(Long pageNum, Long pageSize, String keyword, Long status);

    SysApp getAppDetail(Long id);

     String editAppDetail(SysApp sysApp);


    String deleteApp(Long id);

    AppCreateVO newApp(SysApp sysApp);

    AppTokenResponse getAppToken(String appKey, String appSecret);
}

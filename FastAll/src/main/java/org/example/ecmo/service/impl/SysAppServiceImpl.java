package org.example.ecmo.service.impl;


import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.ecmo.dto.AppCreateVO;
import org.example.ecmo.dto.AppTokenResponse;
import org.example.ecmo.entity.ApiGroup;
import org.example.ecmo.entity.SysApp;
import org.example.ecmo.entity.SysAppGroup;
import org.example.ecmo.exception.BusinessException;
import org.example.ecmo.mapper.SysAppMapper;
import org.example.ecmo.service.ApiGroupService;
import org.example.ecmo.service.SysAppGroupService;
import org.example.ecmo.service.SysAppService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysAppServiceImpl extends ServiceImpl<SysAppMapper, SysApp> implements SysAppService {
    private final SysAppMapper mapper;

    private final SysAppGroupService sysAppGroupService;
    private final ApiGroupService apiGroupService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    @Override
    public Page<SysApp> getApps(Long pageNum, Long pageSize, String keyword, Long status) {
        //参数校验
        if (pageNum == null || pageNum < 1) pageNum = 1L;
        if (pageSize == null || pageSize < 1) pageSize = 10L;

        LambdaQueryWrapper<SysApp> wrapper = Wrappers.<SysApp>lambdaQuery();
        wrapper.eq(SysApp::getDeleted, 0);
        if (status != null) {
            wrapper.eq(SysApp::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysApp::getAppName, keyword);
        }
        wrapper.orderByDesc(SysApp::getCreatedTime);

        Page<SysApp> page = Page.of(pageNum, pageSize);
        return mapper.selectPage(page, wrapper);
    }

    @Override
    public SysApp getAppDetail(Long id) {
        if(id==null)
         throw  new RuntimeException("应用ID为空:"+id);
        return mapper.selectById(id);
    }

    @Override
    public String editAppDetail(SysApp sysApp) {
        //校验 ID
        if (sysApp.getId() == null) {
            throw new RuntimeException("应用ID不能为空");
        }

        //检查是否存在
        SysApp existing = this.getById(sysApp.getId());
        if (existing == null) {
            throw new RuntimeException("应用不存在: " + sysApp.getId());
        }

        //更新允许修改的字段
        LambdaUpdateWrapper<SysApp> updateWrapper = Wrappers.<SysApp>lambdaUpdate();
        updateWrapper.eq(SysApp::getId, sysApp.getId());
        if (sysApp.getAppName() != null) {
            updateWrapper.set(SysApp::getAppName, sysApp.getAppName());
        }
        if (sysApp.getDescription() != null) {
            updateWrapper.set(SysApp::getDescription, sysApp.getDescription());
        }
        if (sysApp.getIconColor() != null) {
            updateWrapper.set(SysApp::getIconColor, sysApp.getIconColor());
        }
        if (sysApp.getStatus() != null) {
            updateWrapper.set(SysApp::getStatus, sysApp.getStatus());
        }
        if (sysApp.getConfig() != null) {
            updateWrapper.set(SysApp::getConfig, sysApp.getConfig());
        }

        // 执行更新
        int update = mapper.update(null, updateWrapper);
        if(update<0)
          throw new RuntimeException("更新失败:"+sysApp.getId());
        return "更新成功";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String deleteApp(Long id) {
        //校验
        if (id == null || id <= 0) {
            throw new RuntimeException("应用ID无效: " + id);
        }
        SysApp existing = this.getById(id);
        if (existing == null) {
            throw new RuntimeException( "应用不存在: " + id);
        }
        if (existing.getStatus() == 1) {
            throw new RuntimeException("请先停用应用再删除");
        }

        // 执行删除
        LambdaUpdateWrapper<SysApp> updateWrapper = Wrappers.<SysApp>lambdaUpdate();
        updateWrapper.eq(SysApp::getId, id)
                .eq(SysApp::getDeleted, 0)   // 防止重复删除
                .set(SysApp::getDeleted, 1)
                .set(SysApp::getUpdatedBy, getCurrentUserId())
                .set(SysApp::getUpdatedTime, LocalDateTime.now());

        boolean deleted = this.update(updateWrapper);
        if (!deleted) {
            throw new RuntimeException("删除失败，请刷新后重试");
        }

        // 5. 级联处理（示例：解绑数据表组关联）
        // sysAppGroupService.deleteByAppId(id);

        // 6. 审计日志

        // 7. 返回结果
        return "应用 [" + existing.getAppName() + "] 已删除";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppCreateVO newApp(SysApp sysApp) {
        //基础参数校验
        validateAppParams(sysApp);

        //提前校验并获取去重后的有效 groupIds
        List<Long> distinctGroupIds = validateAndGetDistinctGroupIds(sysApp.getGroupIds());

        //生成凭证
        String appKey = "APP" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String rawSecret = UUID.randomUUID().toString().replace("-", "");

        //填充应用数据
        sysApp.setAppKey(appKey);
        sysApp.setAppSecret(encoder.encode(rawSecret));
        sysApp.setStatus(1);
        sysApp.setDeleted(0);
        sysApp.setCreatedBy(getCurrentUserId());
        sysApp.setCreatedTime(LocalDateTime.now());
        sysApp.setUpdatedBy(getCurrentUserId());
        sysApp.setUpdatedTime(LocalDateTime.now());

        //入库
        mapper.insert(sysApp);

        //处理关联表
        List<SysAppGroup> appGroups = distinctGroupIds.stream().map(gid -> {
            SysAppGroup ag = new SysAppGroup();
            ag.setAppId(sysApp.getId());
            ag.setGroupId(gid);
            return ag;
        }).collect(Collectors.toList());
        sysAppGroupService.saveBatch(appGroups);

        // 审计日志
        log.info("[AUDIT] action=CREATE_APP, appId={}, appName={}, appKey={}, groupCount={}, operator={}",
                sysApp.getId(), sysApp.getAppName(), appKey, distinctGroupIds.size(), getCurrentOperator());

        //返回包含原始密钥的凭证（仅一次）
        return new AppCreateVO(sysApp.getId(), appKey, rawSecret);
    }


    private void validateAppParams(SysApp sysApp) {
        if (!StringUtils.hasText(sysApp.getAppName())) {
            throw new BusinessException(400, "应用名称不能为空");
        }
        if (sysApp.getAppName().trim().length() > 100) {
            throw new BusinessException(400, "应用名称长度不能超过100个字符");
        }
        if (sysApp.getDescription() != null && sysApp.getDescription().length() > 500) {
            throw new BusinessException(400, "应用描述长度不能超过500个字符");
        }
        // 名称唯一性检查
        long count = this.lambdaQuery()
                .eq(SysApp::getAppName, sysApp.getAppName())
                .eq(SysApp::getDeleted, 0)
                .count();
        if (count > 0) {
            throw new BusinessException(400, "应用名称已存在: " + sysApp.getAppName());
        }
    }

    private List<Long> validateAndGetDistinctGroupIds(List<Long> groupIds) {
        if (groupIds == null || groupIds.isEmpty()) {
            throw new BusinessException(400, "至少绑定一个数据表组");
        }
        List<Long> distinctIds = groupIds.stream().distinct().collect(Collectors.toList());
        List<ApiGroup> validGroups = apiGroupService.list(
                new LambdaQueryWrapper<ApiGroup>()
                        .in(ApiGroup::getId, distinctIds)
        );
        if (validGroups.size() != distinctIds.size()) {
            throw new BusinessException(400, "存在无效的数据表组");
        }
        return distinctIds;
    }

    @Override
    public AppTokenResponse getAppToken(String appKey, String appSecret) {
        //参数校验
        if (!StringUtils.hasText(appKey) || !StringUtils.hasText(appSecret)) {
            throw new RuntimeException("AppKey 和 AppSecret 不能为空");
        }
        SysApp app = this.lambdaQuery()
                .eq(SysApp::getAppKey, appKey)
                .eq(SysApp::getStatus, 1)
                .eq(SysApp::getDeleted, 0)
                .one();
        if (app == null) {
            throw new RuntimeException("应用不存在或已停用");
        }
        if (!encoder.matches(appSecret, app.getAppSecret())) {
            throw new RuntimeException("AppSecret 错误");
        }

        // 应用通过Sa-Token登录获取凭证
        StpUtil.login(app.getId(), "app");   // "app" 是自定义登录类型
        String tokenValue = StpUtil.getTokenValueByLoginId(app.getId(), "app");

        // 获取过期时间
        long timeout = StpUtil.getTokenTimeout("app");

        log.info("[AUDIT] action=GET_APP_TOKEN, appId={}, appKey={}", app.getId(), appKey);

        return new AppTokenResponse(tokenValue, (int) timeout);
    }


    private Long getCurrentUserId() {
        return StpUtil.getLoginIdAsLong();
    }

    private String getCurrentOperator() {
        Object userName = StpUtil.getSession().get("userName");
        return userName != null ? userName.toString() : "unknown";
    }


}

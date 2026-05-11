package org.example.ecmo.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 应用实体类
 * @author system
 */
@Data
@TableName("sys_app")
public class SysApp {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 应用名称 */
    private String appName;

    /** 应用标识（AppID，公开） */
    private String appKey;

    /** 应用密钥（AppSecret，加密存储） */
    private String appSecret;

    /** 应用描述 */
    private String description;

    /** 绑定的数据表组ID（单表组） */
    @TableField(exist = false)
    private List<Long> groupIds;

    /** 图标颜色 */
    private String iconColor;

    /** 状态：0-停用，1-运行中 */
    private Integer status;

    /** 扩展配置JSON */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private Object config;

    /** 创建人 */
    @TableField(fill = FieldFill.INSERT)
    private Long createdBy;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    /** 更新人 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedTime;

    /** 删除状态：0-未删除，1-已删除 */
    @TableLogic
    private Integer deleted;
}
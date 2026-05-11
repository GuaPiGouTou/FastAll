package org.example.ecmo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 任务列表实体
 * 对应表 task_list
 */
@Data
@TableName(value = "task_list", autoResultMap = true) // autoResultMap = true 用于支持 JSON 类型处理器
public class Task{

    /**
     * 任务ID（雪花算法生成）
     */
    @TableId(type = IdType.ASSIGN_ID) // MyBatis-Plus 雪花算法ID
    private Long id;

    /**
     * 任务名称
     */
    private String name;

    /**
     * 状态：waiting, running, completed, error, paused, stopped
     */
    private TaskStatus status;

    /**
     * 进度（0-100）
     */
    private Integer progress;

    /**
     * 总数据量
     */
    private Integer totalCount;

    /**
     * 成功数
     */
    private Integer successCount;

    /**
     * 失败数
     */
    private Integer failCount;

    /**
     * 错误信息（最新）
     */
    private String errorMessage;

    /**
     * 已重试次数
     */
    private Integer retryCount;

    /**
     * 下次重试时间
     */
    private LocalDateTime nextRetryAt;

    /**
     * 导入配置（JSON）
     * 使用 JacksonTypeHandler 自动处理 JSON 与 Map 的转换
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> importConfig;

    /**
     * 字段映射（JSON）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
//    private Map<String, String> fieldMappings;
    private Object fieldMappings;

    /**
     * 执行日志（JSON 数组）
     * 使用 List<Map<String, Object>> 可以存储结构化日志
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> logs;

    /**
     * 发起时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedAt;

    /**
     * 完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime completedAt;

    /**
     * 创建人
     */
    private String createdBy;
}
/**
 * 任务状态枚举
 */


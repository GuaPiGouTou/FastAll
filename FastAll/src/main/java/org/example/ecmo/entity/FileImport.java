package org.example.ecmo.entity;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.Map;

@Data
public class FileImport {
    /**
     * 任务名称
     */
    @NotBlank(message = "任务名称不能为空")
    private String taskName;
    /**
     * Excel文件路径（必填）
     */
    @NotBlank(message = "文件路径不能为空")
    private String path;

    /**
     * 列映射关系：key=Excel表头名，value=数据库字段名（可选）
     * 如果不传，默认将Excel表头直接作为数据库字段名
     */
//    private Map<String,String> columnMapping;
    private Object columnMapping;

    /**
     * 预期导入数量（必填，用于校验或限制）
     */
    @NotNull(message = "导入数量不能为空")
    @Positive(message = "导入数量必须大于0")
    private Integer count;

    /**
     * 目标数据库表名（必填，用于指定导入到哪张表）
     */
    @NotBlank(message = "表名不能为空")
    private String tableName;
}

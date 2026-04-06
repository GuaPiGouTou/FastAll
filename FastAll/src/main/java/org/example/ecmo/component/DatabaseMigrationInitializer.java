package org.example.ecmo.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DatabaseMigrationInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        try {
            migrateApiDefinitionTable();
        } catch (Exception e) {
            log.error("数据库迁移失败", e);
        }
    }

    private void migrateApiDefinitionTable() {
        String tableName = "api_definition_v1";
        
        addColumnIfNotExists(tableName, "return_fields", "JSON COMMENT '返回字段配置JSON'");
        addColumnIfNotExists(tableName, "request_fields", "JSON COMMENT '请求字段配置JSON'");
        addColumnIfNotExists(tableName, "condition_fields", "JSON COMMENT '查询条件字段配置JSON'");
        addColumnIfNotExists(tableName, "operation_type", "VARCHAR(20) COMMENT '操作类型: list/detail/add/update/delete'");
        addColumnIfNotExists(tableName, "tenant_app_id", "VARCHAR(100) COMMENT '租户应用ID'");
        
        log.info("api_definition_v1 表结构迁移检查完成");
    }

    private void addColumnIfNotExists(String tableName, String columnName, String columnDef) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                Integer.class,
                tableName,
                columnName
            );
            
            if (count != null && count == 0) {
                String sql = String.format("ALTER TABLE %s ADD COLUMN %s %s", tableName, columnName, columnDef);
                jdbcTemplate.execute(sql);
                log.info("已添加列: {}.{}", tableName, columnName);
            } else {
                log.debug("列已存在: {}.{}", tableName, columnName);
            }
        } catch (Exception e) {
            log.warn("检查/添加列 {}.{} 时出错: {}", tableName, columnName, e.getMessage());
        }
    }
}

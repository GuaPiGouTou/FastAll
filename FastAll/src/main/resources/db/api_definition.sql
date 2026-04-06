-- =====================================================
-- API Definition Table - 与 ApiDefinition 实体类完全匹配
-- 基于当前系统 ApiDefinition.java 实体类生成
-- 表名: api_definition_v1
-- =====================================================

DROP TABLE IF EXISTS `api_definition_v1`;

CREATE TABLE `api_definition_v1` (
  -- 主键
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  
  -- API基础信息
  `api_name` VARCHAR(100) NOT NULL COMMENT 'API名称',
  `api_code` VARCHAR(100) NOT NULL COMMENT 'API唯一标识编码',
  `api_path` VARCHAR(200) NOT NULL COMMENT 'API路径',
  `api_method` VARCHAR(10) NOT NULL COMMENT '请求方法(GET/POST/PUT/DELETE)',
  `api_version` VARCHAR(20) NOT NULL DEFAULT 'v1' COMMENT 'API版本号',
  
  -- 分组信息
  `group_id` BIGINT COMMENT '所属分组ID',
  `group_name` VARCHAR(100) COMMENT '所属分组名称',
  `tags` VARCHAR(500) COMMENT '标签，逗号分隔',
  `description` VARCHAR(1000) COMMENT 'API描述',
  
  -- 数据源配置
  `datasource_id` BIGINT COMMENT '数据源ID',
  `datasource_type` VARCHAR(20) DEFAULT 'mysql' COMMENT '数据源类型(mysql/postgresql/mongodb/api)',
  `data_center_group_id` BIGINT COMMENT '数据中心分组ID',
  `table_name` VARCHAR(100) COMMENT '关联表名',
  
  -- 执行模式配置
  `exec_mode` VARCHAR(20) NOT NULL DEFAULT 'AUTO' COMMENT '执行模式: AUTO-自动CRUD, SQL-SQL模式, FLOW-流程编排',
  `sql_template` TEXT COMMENT 'SQL模板',
  `flow_config` JSON COMMENT '流程编排配置JSON',
  
  -- 响应配置
  `response_wrapper` TINYINT NOT NULL DEFAULT 1 COMMENT '是否包装响应(0:否,1:是)',
  `response_template` TEXT COMMENT '响应模板JSON',
  
  -- 安全配置
  `auth_type` VARCHAR(20) NOT NULL DEFAULT 'TOKEN' COMMENT '鉴权类型: PUBLIC-公开, TOKEN-JWT, API_KEY',
  `auth_config` JSON COMMENT '鉴权配置JSON',
  `rate_limit` INT DEFAULT 0 COMMENT '限流配置(每分钟最大请求数, 0表示不限)',
  `ip_whitelist` TEXT COMMENT 'IP白名单，逗号分隔',
  `ip_blacklist` TEXT COMMENT 'IP黑名单，逗号分隔',
  `cors_enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '是否允许跨域(0:否,1:是)',
  
  -- Mock配置
  `mock_enabled` TINYINT NOT NULL DEFAULT 0 COMMENT '是否启用Mock(0:否,1:是)',
  `mock_data` TEXT COMMENT 'Mock数据JSON',
  
  -- 环境配置
  `environment` VARCHAR(20) NOT NULL DEFAULT 'dev' COMMENT '环境: dev/test/prod',
  
  -- 标准CRUD配置（API生成器核心字段）
  `operation_type` VARCHAR(20) COMMENT '操作类型: list/detail/add/update/delete',
  `tenant_app_id` VARCHAR(100) COMMENT '租户应用ID',
  `return_fields` JSON COMMENT '返回字段配置JSON',
  `request_fields` JSON COMMENT '请求字段配置JSON',
  `condition_fields` JSON COMMENT '查询条件字段配置JSON',
  
  -- 状态管理
  `status` VARCHAR(20) NOT NULL DEFAULT 'draft' COMMENT '状态: draft-草稿, published-已发布, offline-已下线',
  `publish_time` DATETIME COMMENT '发布时间',
  `publish_user` VARCHAR(50) COMMENT '发布人',
  
  -- 统计信息
  `call_count` BIGINT DEFAULT 0 COMMENT '调用次数',
  `avg_execute_time` INT DEFAULT 0 COMMENT '平均执行时间(ms)',
  `error_count` BIGINT DEFAULT 0 COMMENT '错误次数',
  
  -- 审计字段
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_user` VARCHAR(50) COMMENT '创建人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_user` VARCHAR(50) COMMENT '更新人',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除(0:未删除,1:已删除)',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_api_code_version` (`api_code`, `api_version`),
  KEY `idx_api_path_method` (`api_path`, `api_method`),
  KEY `idx_group_id` (`group_id`),
  KEY `idx_status` (`status`),
  KEY `idx_table_name` (`table_name`),
  KEY `idx_operation_type` (`operation_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='API定义表';

-- ============================================================
-- BASE-MUMS: 认证与授权表结构
-- Phase 1 - 核心RBAC
-- ============================================================

CREATE DATABASE IF NOT EXISTS `base_mums` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `base_mums`;

-- ----------------------------
-- 1. 系统用户表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id`              BIGINT        NOT NULL COMMENT '主键（雪花ID）',
    `username`        VARCHAR(64)   NOT NULL COMMENT '登录用户名',
    `password`        VARCHAR(256)  NOT NULL COMMENT 'BCrypt加密后的密码',
    `nickname`        VARCHAR(64)   DEFAULT NULL COMMENT '显示名称',
    `email`           VARCHAR(128)  DEFAULT NULL COMMENT '邮箱地址',
    `phone`           VARCHAR(20)   DEFAULT NULL COMMENT '手机号码',
    `avatar`          VARCHAR(512)  DEFAULT NULL COMMENT '头像图片URL',
    `status`          TINYINT       NOT NULL DEFAULT 1 COMMENT '0=禁用, 1=启用',
    `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    `deleted`         TINYINT       NOT NULL DEFAULT 0 COMMENT '0=未删除, 1=已删除（逻辑删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_status` (`status`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- ----------------------------
-- 2. 系统角色表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id`              BIGINT        NOT NULL COMMENT '主键（雪花ID）',
    `role_code`       VARCHAR(64)   NOT NULL COMMENT '角色编码（如：ADMIN, OPERATOR）',
    `role_name`       VARCHAR(64)   NOT NULL COMMENT '角色显示名称',
    `description`     VARCHAR(256)  DEFAULT NULL COMMENT '角色描述',
    `status`          TINYINT       NOT NULL DEFAULT 1 COMMENT '0=禁用, 1=启用',
    `sort_order`      INT           NOT NULL DEFAULT 0 COMMENT '排序序号',
    `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';

-- ----------------------------
-- 3. 系统权限表
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
    `id`              BIGINT        NOT NULL COMMENT '主键（雪花ID）',
    `parent_id`       BIGINT        NOT NULL DEFAULT 0 COMMENT '父权限ID（0=根节点）',
    `permission_code` VARCHAR(128)  NOT NULL COMMENT '权限编码（如：sys:user:add）',
    `permission_name` VARCHAR(64)   NOT NULL COMMENT '权限显示名称',
    `permission_type` TINYINT       NOT NULL COMMENT '类型：1=菜单, 2=按钮, 3=API',
    `path`            VARCHAR(256)  DEFAULT NULL COMMENT '前端路由路径（菜单类型）',
    `component`       VARCHAR(256)  DEFAULT NULL COMMENT '前端组件路径（菜单类型）',
    `icon`            VARCHAR(128)  DEFAULT NULL COMMENT '菜单图标类名',
    `sort_order`      INT           NOT NULL DEFAULT 0 COMMENT '排序序号',
    `status`          TINYINT       NOT NULL DEFAULT 1 COMMENT '0=禁用, 1=启用',
    `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统权限表';

-- ----------------------------
-- 4. 用户-角色关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `id`              BIGINT        NOT NULL COMMENT '主键',
    `user_id`         BIGINT        NOT NULL COMMENT '用户ID',
    `role_id`         BIGINT        NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户-角色关联表';

-- ----------------------------
-- 5. 角色-权限关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
    `id`              BIGINT        NOT NULL COMMENT '主键',
    `role_id`         BIGINT        NOT NULL COMMENT '角色ID',
    `permission_id`   BIGINT        NOT NULL COMMENT '权限ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色-权限关联表';

-- ----------------------------
-- 6. 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
    `id`              BIGINT        NOT NULL COMMENT '主键',
    `module`          VARCHAR(64)   DEFAULT NULL COMMENT '业务模块名称',
    `operation_type`  VARCHAR(32)   DEFAULT NULL COMMENT '操作类型：LOGIN, INSERT, UPDATE, DELETE, SELECT, EXPORT',
    `description`     VARCHAR(512)  DEFAULT NULL COMMENT '操作描述',
    `request_method`  VARCHAR(10)   DEFAULT NULL COMMENT 'HTTP方法：GET, POST, PUT, DELETE',
    `request_url`     VARCHAR(512)  DEFAULT NULL COMMENT '请求URL',
    `request_params`  TEXT          DEFAULT NULL COMMENT '请求参数（JSON）',
    `response_result` TEXT          DEFAULT NULL COMMENT '响应结果（JSON截断）',
    `operator_id`     BIGINT        DEFAULT NULL COMMENT '操作人用户ID',
    `operator_name`   VARCHAR(64)   DEFAULT NULL COMMENT '操作人用户名',
    `ip_address`      VARCHAR(64)   DEFAULT NULL COMMENT '客户端IP地址',
    `cost_time`       BIGINT        DEFAULT NULL COMMENT '耗时（毫秒）',
    `status`          TINYINT       NOT NULL DEFAULT 1 COMMENT '0=失败, 1=成功',
    `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_module` (`module`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统操作日志表';

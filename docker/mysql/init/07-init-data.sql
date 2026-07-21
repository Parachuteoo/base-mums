-- ============================================================
-- BASE-MUMS: 数据报表与仪表盘表结构
-- Phase 5 - Data Service
-- ============================================================
USE `base_mums`;

-- ----------------------------
-- 24. 报表缓存表
-- ----------------------------
DROP TABLE IF EXISTS `report_cache`;
CREATE TABLE `report_cache` (
    `id`            BIGINT        NOT NULL COMMENT '主键',
    `report_type`   VARCHAR(32)   NOT NULL COMMENT '报表类型标识',
    `report_data`   JSON          DEFAULT NULL COMMENT '报表数据（JSON格式）',
    `generated_at`  DATETIME      NOT NULL COMMENT '数据生成时间',
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_report_type` (`report_type`),
    KEY `idx_generated_at` (`generated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报表缓存表';

-- ----------------------------
-- 25. 仪表盘小组件表
-- ----------------------------
DROP TABLE IF EXISTS `dashboard_widget`;
CREATE TABLE `dashboard_widget` (
    `id`            BIGINT        NOT NULL COMMENT '主键',
    `widget_name`   VARCHAR(128)  NOT NULL COMMENT '小组件名称',
    `widget_type`   VARCHAR(32)   NOT NULL COMMENT '组件类型（CHART/COUNTER/TABLE/LIST）',
    `config`        JSON          DEFAULT NULL COMMENT '组件配置（JSON格式）',
    `position`      INT           NOT NULL DEFAULT 0 COMMENT '排序位置',
    `status`        TINYINT       NOT NULL DEFAULT 1 COMMENT '0=禁用, 1=启用',
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_position` (`position`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仪表盘小组件表';

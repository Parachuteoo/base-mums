-- ============================================================
-- BASE-MUMS: 预约表结构 (reservation_db)
-- ============================================================

USE `reservation_db`;

-- ----------------------------
-- 8. 展览时段库存表
-- ----------------------------
DROP TABLE IF EXISTS `exhibition_time_slot`;
CREATE TABLE `exhibition_time_slot` (
    `id`                BIGINT        NOT NULL COMMENT '主键',
    `exhibition_id`     BIGINT        NOT NULL COMMENT 'FK -> exhibition.id',
    `slot_date`         DATE          NOT NULL COMMENT '时段日期',
    `start_time`        TIME          NOT NULL COMMENT '时段开始时间',
    `end_time`          TIME          NOT NULL COMMENT '时段结束时间',
    `max_capacity`      INT           NOT NULL DEFAULT 100 COMMENT '最大预约数',
    `reserved_count`    INT           NOT NULL DEFAULT 0 COMMENT '当前已预约数',
    `status`            TINYINT       NOT NULL DEFAULT 1 COMMENT '0=禁用, 1=启用',
    `create_time`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`           TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_exhibition_id` (`exhibition_id`),
    KEY `idx_slot_date` (`slot_date`),
    KEY `idx_exhibition_date` (`exhibition_id`, `slot_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='展览时段库存表';

-- ----------------------------
-- 9. 票价配置表
-- ----------------------------
DROP TABLE IF EXISTS `ticket_price_config`;
CREATE TABLE `ticket_price_config` (
    `id`                BIGINT        NOT NULL COMMENT '主键',
    `exhibition_id`     BIGINT        NOT NULL COMMENT 'FK -> exhibition.id',
    `ticket_type`       VARCHAR(32)   NOT NULL COMMENT '票种：FREE, ADULT, CHILD, STUDENT, SENIOR, GROUP',
    `price`             DECIMAL(10,2) NOT NULL COMMENT '票价',
    `description`       VARCHAR(256)  DEFAULT NULL COMMENT '票价说明',
    `status`            TINYINT       NOT NULL DEFAULT 1 COMMENT '0=禁用, 1=启用',
    `create_time`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`           TINYINT       NOT NULL DEFAULT 0,
    `active_ticket_type` VARCHAR(32)  GENERATED ALWAYS AS (CASE WHEN `deleted` = 0 THEN `ticket_type` ELSE NULL END) STORED COMMENT '仅用于约束未删除票种唯一',
    PRIMARY KEY (`id`),
    KEY `idx_exhibition_id` (`exhibition_id`),
    UNIQUE KEY `uk_exhibition_active_ticket_type` (`exhibition_id`, `active_ticket_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='票价配置表';

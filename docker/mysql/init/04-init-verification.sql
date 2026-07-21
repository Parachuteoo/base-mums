-- ============================================================
-- BASE-MUMS: 核销与在馆人数组表结构
-- Phase 3 - Verification Service
-- ============================================================

USE `base_mums`;

-- ----------------------------
-- 14. 核销记录表
-- ----------------------------
DROP TABLE IF EXISTS `verify_record`;
CREATE TABLE `verify_record` (
    `id`               BIGINT         NOT NULL COMMENT '主键（雪花ID）',
    `ticket_id`        BIGINT         DEFAULT NULL COMMENT 'FK -> ticket.id；二维码无法解析时为空',
    `ticket_no`        VARCHAR(32)    NOT NULL COMMENT 'FK -> ticket.ticket_no',
    `device_id`        VARCHAR(64)    DEFAULT NULL COMMENT '核销设备ID',
    `operator_id`      BIGINT         DEFAULT NULL COMMENT '核销员用户ID',
    `verify_status`    VARCHAR(16)    NOT NULL COMMENT 'SUCCESS/FAILED/DUPLICATE',
    `fail_reason`      VARCHAR(128)   DEFAULT NULL COMMENT '失败原因',
    `create_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_ticket_no` (`ticket_no`),
    KEY `idx_device_id` (`device_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='核销记录表';

-- ----------------------------
-- 15. 在馆人数实时统计表
-- ----------------------------
DROP TABLE IF EXISTS `museum_occupancy`;
CREATE TABLE `museum_occupancy` (
    `id`               BIGINT         NOT NULL COMMENT '主键',
    `exhibition_id`    BIGINT         NOT NULL COMMENT 'FK -> exhibition.id',
    `venue`            VARCHAR(128)   NOT NULL COMMENT '展馆/展区',
    `current_count`    INT            NOT NULL DEFAULT 0 COMMENT '当前在馆人数',
    `max_capacity`     INT            NOT NULL DEFAULT 500 COMMENT '场馆最大容量',
    `update_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_exhibition_venue` (`exhibition_id`, `venue`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='在馆人数实时统计表';

INSERT IGNORE INTO `museum_occupancy` (`id`, `exhibition_id`, `venue`, `current_count`, `max_capacity`)
SELECT `id`, `id`, 'Default', 0, 1000
FROM `exhibition_db`.`exhibition`
WHERE `deleted` = 0;

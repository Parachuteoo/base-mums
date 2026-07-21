-- ============================================================
-- BASE-MUMS: 展览表结构 (exhibition_db)
-- ============================================================

USE `exhibition_db`;

-- ----------------------------
-- 7. 展览表
-- ----------------------------
DROP TABLE IF EXISTS `exhibition`;
CREATE TABLE `exhibition` (
    `id`                BIGINT        NOT NULL COMMENT '主键',
    `exhibition_code`   VARCHAR(64)   NOT NULL COMMENT '展览唯一编码',
    `exhibition_name`   VARCHAR(128)  NOT NULL COMMENT '展览名称',
    `description`       TEXT          DEFAULT NULL COMMENT '展览描述',
    `start_date`        DATE          NOT NULL COMMENT '展览开始日期',
    `end_date`          DATE          NOT NULL COMMENT '展览结束日期',
    `status`            TINYINT       NOT NULL DEFAULT 0 COMMENT '0=草稿, 1=已发布, 2=已关闭',
    `poster_url`        VARCHAR(512)  DEFAULT NULL COMMENT '海报图片URL',
    `organizer`         VARCHAR(128)  DEFAULT NULL COMMENT '主办方',
    `venue`             VARCHAR(128)  DEFAULT NULL COMMENT '展馆地点',
    `create_time`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`           TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_exhibition_code` (`exhibition_code`),
    KEY `idx_status` (`status`),
    KEY `idx_date_range` (`start_date`, `end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='展览表';

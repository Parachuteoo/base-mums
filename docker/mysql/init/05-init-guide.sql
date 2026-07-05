-- ============================================================
-- BASE-MUMS: 讲解服务表结构
-- Phase 4 - Guide Service
-- ============================================================
USE `base_mums`;

-- ----------------------------
-- 16. 讲解员表
-- ----------------------------
DROP TABLE IF EXISTS `guide`;
CREATE TABLE `guide` (
    `id`            BIGINT        NOT NULL COMMENT '主键',
    `name`          VARCHAR(64)   NOT NULL COMMENT '讲解员姓名',
    `avatar`        VARCHAR(512)  DEFAULT NULL COMMENT '照片URL',
    `languages`     VARCHAR(256)  DEFAULT NULL COMMENT '擅长语言（逗号分隔）',
    `bio`           TEXT          DEFAULT NULL COMMENT '个人简介',
    `status`        TINYINT       NOT NULL DEFAULT 1 COMMENT '0=禁用, 1=启用',
    `rating`        DECIMAL(3,2)  NOT NULL DEFAULT 5.00 COMMENT '综合评分',
    `review_count`  INT           NOT NULL DEFAULT 0 COMMENT '评价数量',
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_rating` (`rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讲解员表';

-- ----------------------------
-- 17. 讲解员排班表
-- ----------------------------
DROP TABLE IF EXISTS `guide_schedule`;
CREATE TABLE `guide_schedule` (
    `id`            BIGINT        NOT NULL COMMENT '主键',
    `guide_id`      BIGINT        NOT NULL COMMENT 'FK -> guide.id',
    `schedule_date` DATE          NOT NULL COMMENT '排班日期',
    `start_time`    TIME          NOT NULL COMMENT '开始时间',
    `end_time`      TIME          NOT NULL COMMENT '结束时间',
    `status`        TINYINT       NOT NULL DEFAULT 1 COMMENT '0=取消, 1=正常',
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_guide_id` (`guide_id`),
    KEY `idx_date` (`schedule_date`),
    KEY `idx_guide_date` (`guide_id`, `schedule_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讲解员排班表';

-- ----------------------------
-- 18. 讲解预约表
-- ----------------------------
DROP TABLE IF EXISTS `guide_appointment`;
CREATE TABLE `guide_appointment` (
    `id`            BIGINT        NOT NULL COMMENT '主键',
    `user_id`       BIGINT        NOT NULL COMMENT 'FK -> sys_user.id',
    `guide_id`      BIGINT        NOT NULL COMMENT 'FK -> guide.id',
    `schedule_id`   BIGINT        NOT NULL COMMENT 'FK -> guide_schedule.id',
    `exhibition_id` BIGINT        NOT NULL COMMENT 'FK -> exhibition.id',
    `ticket_id`     BIGINT        DEFAULT NULL COMMENT 'FK -> ticket.id（关联门票）',
    `appoint_date`  DATE          NOT NULL COMMENT '预约日期',
    `appoint_status` VARCHAR(16)  NOT NULL DEFAULT 'CONFIRMED' COMMENT 'CONFIRMED/CANCELLED/COMPLETED',
    `remark`        VARCHAR(512)  DEFAULT NULL COMMENT '备注',
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_guide_id` (`guide_id`),
    KEY `idx_schedule_id` (`schedule_id`),
    KEY `idx_date` (`appoint_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讲解预约表';

-- ----------------------------
-- 19. 讲解评价表
-- ----------------------------
DROP TABLE IF EXISTS `guide_review`;
CREATE TABLE `guide_review` (
    `id`            BIGINT        NOT NULL COMMENT '主键',
    `guide_id`      BIGINT        NOT NULL COMMENT 'FK -> guide.id',
    `appointment_id` BIGINT       NOT NULL COMMENT 'FK -> guide_appointment.id',
    `user_id`       BIGINT        NOT NULL COMMENT 'FK -> sys_user.id',
    `score`         TINYINT       NOT NULL COMMENT '评分 1-5',
    `comment`       VARCHAR(1024) DEFAULT NULL COMMENT '评价内容',
    `update_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_guide_id` (`guide_id`),
    KEY `idx_appointment_id` (`appointment_id`),
    UNIQUE KEY `uk_appointment` (`appointment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讲解评价表';

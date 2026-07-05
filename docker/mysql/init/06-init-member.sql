-- ============================================================
-- BASE-MUMS: 会员体系表结构
-- Phase 4 - Member Service
-- ============================================================
USE `base_mums`;

-- ----------------------------
-- 20. 会员表
-- ----------------------------
DROP TABLE IF EXISTS `member`;
CREATE TABLE `member` (
    `id`            BIGINT        NOT NULL COMMENT '主键',
    `user_id`       BIGINT        NOT NULL COMMENT 'FK -> sys_user.id',
    `level`         VARCHAR(16)   NOT NULL DEFAULT 'BRONZE' COMMENT 'BRONZE/SILVER/GOLD/DIAMOND',
    `total_points`  INT           NOT NULL DEFAULT 0 COMMENT '累计积分',
    `available_points` INT        NOT NULL DEFAULT 0 COMMENT '可用积分',
    `member_card_no` VARCHAR(32)  DEFAULT NULL COMMENT '年卡编号',
    `card_expire_at` DATETIME     DEFAULT NULL COMMENT '年卡到期时间',
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_level` (`level`),
    KEY `idx_card_expire` (`card_expire_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- ----------------------------
-- 21. 积分记录表
-- ----------------------------
DROP TABLE IF EXISTS `point_record`;
CREATE TABLE `point_record` (
    `id`            BIGINT        NOT NULL COMMENT '主键',
    `user_id`       BIGINT        NOT NULL COMMENT 'FK -> sys_user.id',
    `member_id`     BIGINT        NOT NULL COMMENT 'FK -> member.id',
    `points`        INT           NOT NULL COMMENT '积分变动（正=获得，负=消耗）',
    `type`          VARCHAR(32)   NOT NULL COMMENT 'PURCHASE/REFUND/EXCHANGE/ADJUST',
    `ref_id`        VARCHAR(64)   DEFAULT NULL COMMENT '关联业务ID（订单号/退款号等）',
    `remark`        VARCHAR(256)  DEFAULT NULL COMMENT '备注',
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_type` (`type`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- ----------------------------
-- 22. 优惠券模板表
-- ----------------------------
DROP TABLE IF EXISTS `coupon_template`;
CREATE TABLE `coupon_template` (
    `id`            BIGINT        NOT NULL COMMENT '主键',
    `coupon_name`   VARCHAR(128)  NOT NULL COMMENT '优惠券名称',
    `coupon_type`   VARCHAR(16)   NOT NULL COMMENT 'DISCOUNT/FIXED',
    `discount_value` DECIMAL(10,2) NOT NULL COMMENT '折扣值（百分比或固定金额）',
    `min_amount`    DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '最低消费金额',
    `max_discount`  DECIMAL(10,2) DEFAULT NULL COMMENT '最大优惠金额（百分比券用）',
    `points_required` INT         NOT NULL DEFAULT 0 COMMENT '兑换所需积分',
    `valid_days`    INT           NOT NULL DEFAULT 30 COMMENT '有效天数',
    `status`        TINYINT       NOT NULL DEFAULT 1 COMMENT '0=禁用, 1=启用',
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板表';

-- ----------------------------
-- 23. 用户优惠券表
-- ----------------------------
DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon` (
    `id`            BIGINT        NOT NULL COMMENT '主键',
    `user_id`       BIGINT        NOT NULL COMMENT 'FK -> sys_user.id',
    `template_id`   BIGINT        NOT NULL COMMENT 'FK -> coupon_template.id',
    `coupon_code`   VARCHAR(32)   NOT NULL COMMENT '券码',
    `status`        VARCHAR(16)   NOT NULL DEFAULT 'UNUSED' COMMENT 'UNUSED/USED/EXPIRED',
    `used_order_no` VARCHAR(32)   DEFAULT NULL COMMENT '使用的订单号',
    `used_time`     DATETIME      DEFAULT NULL COMMENT '使用时间',
    `expire_time`   DATETIME      NOT NULL COMMENT '过期时间',
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_code` (`coupon_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

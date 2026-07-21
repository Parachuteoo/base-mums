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
    `join_time`     DATETIME      DEFAULT NULL COMMENT '主动入会时间',
    `member_card_no` VARCHAR(32)  DEFAULT NULL COMMENT '年卡编号',
    `card_type`     VARCHAR(32)   DEFAULT NULL COMMENT '当前生效年卡方案编码（兼容字段）',
    `card_status`   VARCHAR(16)   NOT NULL DEFAULT 'NONE' COMMENT 'NONE/ACTIVE/EXPIRED',
    `card_start_at` DATETIME      DEFAULT NULL COMMENT '当前年卡开始时间（兼容字段）',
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
-- 20.1 会员年卡权益表（普通/尊享分开计时）
-- ----------------------------
DROP TABLE IF EXISTS `member_card_entitlement`;
CREATE TABLE `member_card_entitlement` (
    `id`               BIGINT       NOT NULL COMMENT '主键',
    `member_id`        BIGINT       NOT NULL COMMENT 'FK -> member.id',
    `card_type`        VARCHAR(32)  NOT NULL COMMENT 'STANDARD_ANNUAL/PREMIUM_ANNUAL',
    `service_start_at` DATETIME     NOT NULL COMMENT '当前这段权益开始消耗时间',
    `expire_at`        DATETIME     NOT NULL COMMENT '权益时长消耗完成时间',
    `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`          TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_member_card_type` (`member_id`, `card_type`),
    KEY `idx_card_expire` (`expire_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员年卡独立权益';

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
    `acquire_type`  VARCHAR(16)   NOT NULL DEFAULT 'POINTS' COMMENT 'POINTS=积分兑换, FLASH_SALE=限时秒杀',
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
    KEY `idx_status` (`status`),
    KEY `idx_acquire_status` (`acquire_type`, `status`, `deleted`)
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

-- ----------------------------
-- 24. 优惠券秒杀活动表
-- ----------------------------
DROP TABLE IF EXISTS `coupon_flash_sale`;
CREATE TABLE `coupon_flash_sale` (
    `id`              BIGINT       NOT NULL COMMENT '主键',
    `template_id`     BIGINT       NOT NULL COMMENT '优惠券模板ID',
    `activity_name`   VARCHAR(128) NOT NULL COMMENT '活动名称',
    `start_time`      DATETIME     NOT NULL COMMENT '开始时间',
    `end_time`        DATETIME     NOT NULL COMMENT '结束时间',
    `total_stock`     INT          NOT NULL COMMENT '总库存',
    `remaining_stock` INT          NOT NULL COMMENT '剩余库存',
    `per_user_limit`  INT          NOT NULL DEFAULT 1 COMMENT '每人限领数量',
    `status`          TINYINT      NOT NULL DEFAULT 0 COMMENT '0=未发布, 1=已发布',
    `version`         INT          NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_flash_sale_visible` (`status`, `end_time`),
    KEY `idx_flash_sale_template` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券秒杀活动表';

-- ----------------------------
-- 25. 优惠券秒杀领取记录表
-- ----------------------------
DROP TABLE IF EXISTS `coupon_flash_sale_record`;
CREATE TABLE `coupon_flash_sale_record` (
    `id`             BIGINT   NOT NULL COMMENT '主键',
    `activity_id`    BIGINT   NOT NULL COMMENT '秒杀活动ID',
    `user_id`        BIGINT   NOT NULL COMMENT '领取用户ID',
    `user_coupon_id` BIGINT   DEFAULT NULL COMMENT '发放的用户券ID',
    `claim_time`     DATETIME NOT NULL COMMENT '领取时间',
    `create_time`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_flash_sale_user` (`activity_id`, `user_id`),
    KEY `idx_flash_sale_coupon` (`user_coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券秒杀领取记录表';

-- ----------------------------
-- 26. 会员人工维护审计表
-- ----------------------------
DROP TABLE IF EXISTS `member_maintenance_record`;
CREATE TABLE `member_maintenance_record` (
    `id`              BIGINT        NOT NULL COMMENT '主键',
    `member_id`       BIGINT        NOT NULL COMMENT '会员档案ID',
    `operator_id`     BIGINT        NOT NULL COMMENT '后台操作员用户ID',
    `action_type`     VARCHAR(32)   NOT NULL COMMENT 'UPDATE_DATES/CANCEL_CARD/CANCEL_MEMBERSHIP/REBIND_USER/ARCHIVE/DELETE_MEMBERSHIP',
    `reason`          VARCHAR(200)  NOT NULL COMMENT '操作原因',
    `before_snapshot` VARCHAR(1000) DEFAULT NULL COMMENT '变更前摘要',
    `after_snapshot`  VARCHAR(1000) DEFAULT NULL COMMENT '变更后摘要',
    `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_member_maintenance_member` (`member_id`, `create_time`),
    KEY `idx_member_maintenance_operator` (`operator_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员人工维护审计记录';

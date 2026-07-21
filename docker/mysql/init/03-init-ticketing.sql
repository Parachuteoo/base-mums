-- ============================================================
-- BASE-MUMS: 票务支付表结构
-- Phase 3 - Ticketing Service
-- ============================================================

USE `base_mums`;

-- ----------------------------
-- 10. 票务订单表
-- ----------------------------
DROP TABLE IF EXISTS `payment_order`;
CREATE TABLE `payment_order` (
    `id`               BIGINT         NOT NULL COMMENT '主键（雪花ID）',
    `order_no`         VARCHAR(32)    NOT NULL COMMENT '订单号（16位，唯一）',
    `user_id`          BIGINT         NOT NULL COMMENT 'FK -> sys_user.id',
    `exhibition_id`    BIGINT         NOT NULL COMMENT 'FK -> exhibition.id',
    `slot_id`          BIGINT         NOT NULL COMMENT 'FK -> exhibition_time_slot.id',
    `total_amount`     DECIMAL(10,2)  NOT NULL COMMENT '订单原价总额',
    `discount_amount`  DECIMAL(10,2)  NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
    `pay_amount`       DECIMAL(10,2)  NOT NULL COMMENT '实付金额',
    `coupon_code`      VARCHAR(64)    DEFAULT NULL COMMENT '使用的优惠券编码',
    `order_status`     VARCHAR(16)    NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID/PAID/PARTIAL_REFUND/FULL_REFUND/CLOSED',
    `payment_method`   VARCHAR(32)    DEFAULT NULL COMMENT 'WECHAT_PAY/COUNTER_CASH/COUNTER_CARD',
    `transaction_id`   VARCHAR(64)    DEFAULT NULL COMMENT '第三方交易流水号',
    `paid_time`        DATETIME       DEFAULT NULL COMMENT '支付完成时间',
    `refund_amount`    DECIMAL(10,2)  NOT NULL DEFAULT 0.00 COMMENT '累计退款金额',
    `onsite_flag`      TINYINT        NOT NULL DEFAULT 0 COMMENT '0=线上订单, 1=现场窗口订单',
    `remark`           VARCHAR(512)   DEFAULT NULL COMMENT '订单备注',
    `create_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`          TINYINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_exhibition_id` (`exhibition_id`),
    KEY `idx_slot_id` (`slot_id`),
    KEY `idx_status` (`order_status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='票务订单表';

-- ----------------------------
-- 11. 订单明细表
-- ----------------------------
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item` (
    `id`               BIGINT         NOT NULL COMMENT '主键（雪花ID）',
    `order_id`         BIGINT         NOT NULL COMMENT 'FK -> payment_order.id',
    `order_no`         VARCHAR(32)    NOT NULL COMMENT '冗余订单号',
    `ticket_type`      VARCHAR(32)    NOT NULL COMMENT '票种：FREE/ADULT/CHILD/STUDENT/SENIOR/GROUP',
    `unit_price`       DECIMAL(10,2)  NOT NULL COMMENT '票种单价',
    `quantity`         INT            NOT NULL COMMENT '该票种购买数量',
    `subtotal`         DECIMAL(10,2)  NOT NULL COMMENT '小计 = unit_price * quantity',
    `create_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`          TINYINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ----------------------------
-- 12. 门票表（一张票一条记录）
-- ----------------------------
DROP TABLE IF EXISTS `ticket`;
CREATE TABLE `ticket` (
    `id`               BIGINT         NOT NULL COMMENT '主键（雪花ID）',
    `ticket_no`        VARCHAR(32)    NOT NULL COMMENT '票号（唯一，用于生成二维码）',
    `order_id`         BIGINT         NOT NULL COMMENT 'FK -> payment_order.id',
    `order_no`         VARCHAR(32)    NOT NULL COMMENT 'FK -> payment_order.order_no',
    `order_item_id`    BIGINT         NOT NULL COMMENT 'FK -> order_item.id',
    `user_id`          BIGINT         NOT NULL COMMENT '持票人用户ID',
    `exhibition_id`    BIGINT         NOT NULL COMMENT 'FK -> exhibition.id',
    `slot_id`          BIGINT         NOT NULL COMMENT 'FK -> exhibition_time_slot.id',
    `ticket_type`      VARCHAR(32)    NOT NULL COMMENT '票种',
    `price`            DECIMAL(10,2)  NOT NULL COMMENT '票价',
    `verify_status`    VARCHAR(16)    NOT NULL DEFAULT 'UNUSED' COMMENT 'UNUSED/USED/REFUNDED',
    `verify_time`      DATETIME       DEFAULT NULL COMMENT '核销时间',
    `verify_device_id` VARCHAR(64)    DEFAULT NULL COMMENT '核销设备ID',
    `create_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`          TINYINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ticket_no` (`ticket_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_exhibition_id` (`exhibition_id`),
    KEY `idx_slot_id` (`slot_id`),
    KEY `idx_verify_status` (`verify_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门票表';

-- ----------------------------
-- 13. 退款记录表
-- ----------------------------
DROP TABLE IF EXISTS `refund_record`;
CREATE TABLE `refund_record` (
    `id`               BIGINT         NOT NULL COMMENT '主键（雪花ID）',
    `order_id`         BIGINT         NOT NULL COMMENT 'FK -> payment_order.id',
    `order_no`         VARCHAR(32)    NOT NULL COMMENT 'FK -> payment_order.order_no',
    `refund_amount`    DECIMAL(10,2)  NOT NULL COMMENT '本次退款金额',
    `refund_reason`    VARCHAR(256)   DEFAULT NULL COMMENT '退款原因',
    `refund_status`    VARCHAR(16)    NOT NULL DEFAULT 'SUCCESS' COMMENT '退款状态',
    `transaction_id`   VARCHAR(64)    DEFAULT NULL COMMENT '退款交易流水号',
    `refund_ticket_ids` VARCHAR(1024) DEFAULT NULL COMMENT '退款的票ID列表（JSON）',
    `applicant_id`     BIGINT         DEFAULT NULL COMMENT '退款申请人ID',
    `operator_id`      BIGINT         DEFAULT NULL COMMENT '审核人ID',
    `review_reason`    VARCHAR(256)   DEFAULT NULL COMMENT '审核意见或驳回原因',
    `review_time`      DATETIME       DEFAULT NULL COMMENT '审核时间',
    `create_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`          TINYINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_refund_status` (`refund_status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款记录表';

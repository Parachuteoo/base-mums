-- ============================================================
-- BASE-MUMS: 通用服务表结构
-- Phase 5 - Common Service
-- ============================================================
USE `base_mums`;

-- ----------------------------
-- 26. 上传文件表
-- ----------------------------
DROP TABLE IF EXISTS `uploaded_file`;
CREATE TABLE `uploaded_file` (
    `id`            BIGINT        NOT NULL COMMENT '主键',
    `original_name` VARCHAR(256)  NOT NULL COMMENT '原始文件名',
    `storage_path`  VARCHAR(512)  NOT NULL COMMENT '存储路径',
    `file_size`     BIGINT        DEFAULT NULL COMMENT '文件大小（字节）',
    `mime_type`     VARCHAR(128)  DEFAULT NULL COMMENT 'MIME类型',
    `uploader_id`   BIGINT        DEFAULT NULL COMMENT '上传者用户ID',
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_uploader_id` (`uploader_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='上传文件表';

-- ----------------------------
-- 27. 通知消息表
-- ----------------------------
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
    `id`                BIGINT        NOT NULL COMMENT '主键',
    `user_id`           BIGINT        NOT NULL COMMENT '接收用户ID',
    `title`             VARCHAR(256)  NOT NULL COMMENT '通知标题',
    `content`           TEXT          DEFAULT NULL COMMENT '通知内容',
    `notification_type` VARCHAR(32)   NOT NULL COMMENT '通知类型（SYSTEM/ORDER/EXHIBITION/MEMBER）',
    `is_read`           TINYINT       NOT NULL DEFAULT 0 COMMENT '0=未读, 1=已读',
    `ref_id`            VARCHAR(64)   DEFAULT NULL COMMENT '关联业务ID',
    `create_time`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`),
    KEY `idx_type` (`notification_type`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知消息表';

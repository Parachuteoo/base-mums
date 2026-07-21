USE member_db;

CREATE TABLE IF NOT EXISTS `member_maintenance_record` (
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

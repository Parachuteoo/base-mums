USE `verification_db`;

-- 无法解析的二维码没有对应 ticket_id，失败审计记录必须允许该字段为空。
ALTER TABLE `verify_record`
    MODIFY COLUMN `ticket_id` BIGINT NULL COMMENT 'FK -> ticket.id；二维码无法解析时为空';

INSERT IGNORE INTO `museum_occupancy` (`id`, `exhibition_id`, `venue`, `current_count`, `max_capacity`)
SELECT `id`, `id`, 'Default', 0, 1000
FROM `exhibition_db`.`exhibition`
WHERE `deleted` = 0;

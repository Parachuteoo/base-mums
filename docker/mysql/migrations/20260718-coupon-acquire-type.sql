-- Split coupon discount form from its exclusive acquisition channel.
USE `member_db`;

ALTER TABLE `coupon_template`
    ADD COLUMN `acquire_type` VARCHAR(16) NOT NULL DEFAULT 'POINTS'
        COMMENT 'POINTS=积分兑换, FLASH_SALE=限时秒杀' AFTER `coupon_type`;

-- Historical templates already attached to a flash-sale activity keep that meaning.
UPDATE `coupon_template` template
SET template.`acquire_type` = 'FLASH_SALE',
    template.`points_required` = 0
WHERE EXISTS (
    SELECT 1
    FROM `coupon_flash_sale` sale
    WHERE sale.`template_id` = template.`id`
);

CREATE INDEX `idx_acquire_status`
    ON `coupon_template` (`acquire_type`, `status`, `deleted`);

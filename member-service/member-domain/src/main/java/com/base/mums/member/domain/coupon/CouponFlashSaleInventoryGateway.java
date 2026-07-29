package com.base.mums.member.domain.coupon;

import java.util.Collection;

/**
 * 秒杀活动 Redis 库存网关。
 *
 * <p>Redis 负责在高并发入口处原子判重和预扣库存，MySQL 仍然是最终事实来源。</p>
 */
public interface CouponFlashSaleInventoryGateway {

    ClaimResult claim(Long activityId, Long userId);

    /**
     * 使用 MySQL 中的活动库存和领取用户重建 Redis 快照。
     */
    void synchronize(CouponFlashSale flashSale, Collection<Long> claimedUserIds);

    /**
     * 数据库事务失败时回滚本次 Redis 预扣。
     */
    void compensate(Long activityId, Long userId);

    /**
     * 删除活动缓存；下一次领取会从 MySQL 重建。
     */
    void evict(Long activityId);

    /**
     * @return Redis 实时库存；缓存不存在时返回 -1
     */
    int getRemaining(Long activityId);

    enum ClaimStatus {
        SUCCESS,
        SOLD_OUT,
        DUPLICATE,
        CACHE_MISS,
        UPCOMING,
        ENDED,
        OFFLINE
    }

    record ClaimResult(ClaimStatus status, int remainingStock) {

        public boolean isSuccess() {
            return status == ClaimStatus.SUCCESS;
        }
    }
}

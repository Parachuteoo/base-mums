package com.base.mums.reservation.domain.gateway;

/**
 * 库存网关 — Redis 原子库存操作
 */
public interface InventoryGateway {

    /**
     * 预扣库存（Lua 原子操作）
     * @param slotId 时段 ID
     * @param quantity 预约数量
     * @return true=扣减成功, false=库存不足
     */
    boolean deduct(Long slotId, int quantity);

    /**
     * 回补库存
     * @param slotId 时段 ID
     * @param quantity 回补数量
     */
    void refund(Long slotId, int quantity);

    /**
     * 查询 Redis 剩余库存
     * @param slotId 时段 ID
     * @return 剩余可预约数，-1 表示 key 不存在
     */
    int getRemaining(Long slotId);

    /**
     * 初始化某个时段的 Redis 库存
     * @param slotId 时段 ID
     * @param totalCapacity 总容量
     */
    void initSlot(Long slotId, int totalCapacity);

    /**
     * 获取已预约数
     * @param slotId 时段 ID
     * @return 已预约数
     */
    int getReserved(Long slotId);

    /**
     * 检查是否超过预警线（80%）
     * @param slotId 时段 ID
     * @return true=超过预警线
     */
    boolean isNearCapacity(Long slotId);
}

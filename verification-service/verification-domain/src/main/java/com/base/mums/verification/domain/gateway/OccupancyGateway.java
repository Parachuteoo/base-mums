package com.base.mums.verification.domain.gateway;

/** 在馆人数实时计数器（Redis 原子操作） */
public interface OccupancyGateway {

    /** 入场 +1，返回新人数 */
    /** 原子增加人数；达到容量上限时返回 -1。 */
    int increment(Long exhibitionId, String venue, int maxCapacity);

    /** 出场 -1，返回新人数（不低于0） */
    int decrement(Long exhibitionId, String venue);

    /** 查询当前在馆人数 */
    /** 返回实时人数；Redis 尚未初始化时返回 -1。 */
    int getCurrent(Long exhibitionId, String venue);

    /** 初始化某个展馆的计数器 */
    void init(Long exhibitionId, String venue, int initialCount);
}

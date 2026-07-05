package com.base.mums.verification.domain.gateway;

/** 在馆人数实时计数器（Redis 原子操作） */
public interface OccupancyGateway {

    /** 入场 +1，返回新人数 */
    int increment(Long exhibitionId, String venue);

    /** 出场 -1，返回新人数（不低于0） */
    int decrement(Long exhibitionId, String venue);

    /** 查询当前在馆人数 */
    int getCurrent(Long exhibitionId, String venue);

    /** 初始化某个展馆的计数器 */
    void init(Long exhibitionId, String venue, int initialCount);
}

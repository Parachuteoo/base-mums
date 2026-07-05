package com.base.mums.reservation.app.service;

import com.base.mums.reservation.app.dto.ReserveCommand;
import com.base.mums.reservation.app.dto.ReserveResultDTO;

public interface ReservationService {

    /**
     * 预约库存预扣（Redis Lua 原子操作）
     * 成功后设置 15 分钟 TTL，超时自动回补
     */
    ReserveResultDTO reserve(ReserveCommand cmd);

    /** 取消预约，回补库存 */
    ReserveResultDTO cancel(Long slotId, int quantity);

    /** 确认预约（支付完成后调用，持久化到 MySQL） */
    void confirm(Long slotId, int quantity);
}

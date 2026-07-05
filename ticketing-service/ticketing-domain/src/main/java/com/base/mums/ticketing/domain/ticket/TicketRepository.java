package com.base.mums.ticketing.domain.ticket;

import java.util.List;
import java.util.Optional;

public interface TicketRepository {

    Ticket save(Ticket ticket);

    Optional<Ticket> findById(Long id);

    Optional<Ticket> findByTicketNo(String ticketNo);

    List<Ticket> findByOrderId(Long orderId);

    List<Ticket> findByOrderNo(String orderNo);

    List<Ticket> findByUserId(Long userId);

    void batchSave(List<Ticket> tickets);

    int batchUpdateVerifyStatus(List<Long> ids, String verifyStatus);

    int batchUpdateByVerifyStatus(List<String> ticketNos, String verifyStatus, String deviceId);

    /** 按订单查未核销的票 */
    List<Ticket> findUnusedByOrderId(Long orderId);
}

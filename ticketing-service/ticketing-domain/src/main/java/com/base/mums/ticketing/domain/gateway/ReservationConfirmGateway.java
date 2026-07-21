package com.base.mums.ticketing.domain.gateway;

/** 调用 Reservation Service 确认/取消预约 */
public interface ReservationConfirmGateway {

    void reserveReservation(Long slotId, Long userId, int quantity);

    void confirmReservation(Long slotId, int quantity);

    void cancelReservation(Long slotId, int quantity);
}

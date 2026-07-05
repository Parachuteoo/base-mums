package com.base.mums.ticketing.domain.gateway;

/** 调用 Reservation Service 确认/取消预约 */
public interface ReservationConfirmGateway {

    void confirmReservation(Long slotId, int quantity);

    void cancelReservation(Long slotId, int quantity);
}

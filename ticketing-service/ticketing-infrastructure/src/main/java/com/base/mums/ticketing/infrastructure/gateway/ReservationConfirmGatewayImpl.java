package com.base.mums.ticketing.infrastructure.gateway;

import com.base.mums.ticketing.domain.gateway.ReservationConfirmGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class ReservationConfirmGatewayImpl implements ReservationConfirmGateway {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String reservationUrl;

    public ReservationConfirmGatewayImpl(
            @Value("${reservation.service.url:http://localhost:8083}") String reservationUrl) {
        this.reservationUrl = reservationUrl;
    }

    @Override
    public void confirmReservation(Long slotId, int quantity) {
        try {
            restTemplate.postForObject(reservationUrl + "/api/reservation/confirm?slotId=" + slotId + "&quantity=" + quantity, null, Void.class);
        } catch (Exception e) {
            log.error("Failed to confirm reservation: slotId={}, quantity={}", slotId, quantity, e);
        }
    }

    @Override
    public void cancelReservation(Long slotId, int quantity) {
        try {
            restTemplate.postForObject(reservationUrl + "/api/reservation/cancel?slotId=" + slotId + "&quantity=" + quantity, null, Void.class);
        } catch (Exception e) {
            log.error("Failed to cancel reservation: slotId={}, quantity={}", slotId, quantity, e);
        }
    }
}

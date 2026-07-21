package com.base.mums.ticketing.infrastructure.gateway;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.ticketing.domain.gateway.ReservationConfirmGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class ReservationConfirmGatewayImpl implements ReservationConfirmGateway {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String reservationUrl;

    public ReservationConfirmGatewayImpl(
            @Value("${reservation.service.url:http://localhost:8083}") String reservationUrl) {
        this.reservationUrl = reservationUrl;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void reserveReservation(Long slotId, Long userId, int quantity) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("slot_id", slotId);
        request.put("user_id", userId);
        request.put("quantity", quantity);
        Map<String, Object> response = restTemplate.postForObject(
                reservationUrl + "/api/reservation",
                new HttpEntity<>(request, ForwardedAuthHeaders.current()), Map.class);
        Number code = response == null ? null : (Number) response.get("code");
        Map<String, Object> data = response == null ? null : (Map<String, Object>) response.get("data");
        if (code == null || code.intValue() != 200 || data == null || !Boolean.TRUE.equals(data.get("success"))) {
            String message = response == null ? "预约服务暂不可用"
                    : String.valueOf(response.getOrDefault("message", "该时段余票不足"));
            throw new BusinessException(400, message);
        }
    }

    @Override
    public void confirmReservation(Long slotId, int quantity) {
        restTemplate.postForObject(
                reservationUrl + "/api/reservation/confirm?slotId=" + slotId + "&quantity=" + quantity,
                new HttpEntity<>(null, ForwardedAuthHeaders.current()), Void.class);
    }

    @Override
    public void cancelReservation(Long slotId, int quantity) {
        restTemplate.postForObject(
                reservationUrl + "/api/reservation/cancel?slotId=" + slotId + "&quantity=" + quantity,
                new HttpEntity<>(null, ForwardedAuthHeaders.current()), Void.class);
    }
}

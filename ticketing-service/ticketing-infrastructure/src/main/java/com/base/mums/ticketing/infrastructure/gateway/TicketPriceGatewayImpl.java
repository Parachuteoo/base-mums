package com.base.mums.ticketing.infrastructure.gateway;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.ticketing.domain.gateway.TicketPriceGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
public class TicketPriceGatewayImpl implements TicketPriceGateway {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String reservationUrl;

    public TicketPriceGatewayImpl(
            @Value("${reservation.service.url:http://localhost:8083}") String reservationUrl) {
        this.reservationUrl = reservationUrl;
    }

    @Override
    @SuppressWarnings("unchecked")
    public BigDecimal getPrice(Long exhibitionId, String ticketType) {
        Map<String, Object> response = restTemplate.getForObject(
                reservationUrl + "/api/ticket-price/exhibition/" + exhibitionId, Map.class);
        if (response == null || ((Number) response.getOrDefault("code", 500)).intValue() != 200) {
            throw new BusinessException(502, "票价服务暂不可用");
        }
        List<Map<String, Object>> prices = (List<Map<String, Object>>) response.get("data");
        if (prices == null) {
            throw new BusinessException(400, "该展览尚未配置票价");
        }
        return prices.stream()
                .filter(item -> ticketType.equals(String.valueOf(
                        item.getOrDefault("ticket_type", item.get("ticketType")))))
                .filter(item -> Number.class.isInstance(item.getOrDefault("status", 1))
                        && ((Number) item.getOrDefault("status", 1)).intValue() == 1)
                .map(item -> item.get("price"))
                .filter(value -> value != null)
                .map(value -> new BigDecimal(String.valueOf(value)))
                .findFirst()
                .orElseThrow(() -> new BusinessException(400, "票种不可用: " + ticketType));
    }
}

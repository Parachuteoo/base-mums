package com.base.mums.ticketing.infrastructure.gateway;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.ticketing.domain.gateway.TicketPriceGateway;
import feign.FeignException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class TicketPriceGatewayImpl implements TicketPriceGateway {

    private final ReservationFeignClient reservationClient;

    public TicketPriceGatewayImpl(ReservationFeignClient reservationClient) {
        this.reservationClient = reservationClient;
    }

    @Override
    public BigDecimal getPrice(Long exhibitionId, String ticketType) {
        try {
            ReservationFeignClient.ApiResponse<List<ReservationFeignClient.TicketPrice>> response =
                    reservationClient.findTicketPrices(exhibitionId);
            if (response == null || response.code() == null || response.code() != 200) {
                throw new BusinessException(502, "票价服务暂不可用");
            }
            List<ReservationFeignClient.TicketPrice> prices = response.data();
            if (prices == null) {
                throw new BusinessException(400, "该展览尚未配置票价");
            }
            return prices.stream()
                    .filter(item -> ticketType.equals(item.ticketType()))
                    .filter(item -> item.status() != null && item.status() == 1)
                    .map(ReservationFeignClient.TicketPrice::price)
                    .filter(value -> value != null)
                    .findFirst()
                    .orElseThrow(() -> new BusinessException(400, "票种不可用: " + ticketType));
        } catch (BusinessException exception) {
            throw exception;
        } catch (FeignException exception) {
            throw new BusinessException(502, "票价服务暂不可用");
        }
    }
}

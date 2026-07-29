package com.base.mums.ticketing.infrastructure.gateway;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 预约服务的声明式 HTTP 客户端。
 *
 * <p>只描述 reservation-service 对外契约，业务侧仍通过
 * {@link com.base.mums.ticketing.domain.gateway.ReservationConfirmGateway} 访问，
 * 避免应用层直接依赖远程调用技术。</p>
 */
@FeignClient(
        name = "reservation-service",
        configuration = ReservationFeignConfiguration.class)
public interface ReservationFeignClient {

    @PostMapping("/api/reservation")
    ApiResponse<ReserveResult> reserve(@RequestBody ReserveRequest request);

    @PostMapping("/api/reservation/confirm")
    ApiResponse<Void> confirm(@RequestParam("slotId") Long slotId,
                              @RequestParam("quantity") int quantity);

    @PostMapping("/api/reservation/cancel")
    ApiResponse<ReserveResult> cancel(@RequestParam("slotId") Long slotId,
                                     @RequestParam("quantity") int quantity);

    @GetMapping("/api/ticket-price/exhibition/{exhibitionId}")
    ApiResponse<List<TicketPrice>> findTicketPrices(
            @PathVariable("exhibitionId") Long exhibitionId);

    record ReserveRequest(Long slotId, Long userId, Integer quantity, String ticketType) {
    }

    record ReserveResult(boolean success,
                         Long slotId,
                         Integer quantity,
                         String message,
                         Integer remainingAfter) {
    }

    record TicketPrice(Long id,
                       Long exhibitionId,
                       String ticketType,
                       BigDecimal price,
                       String description,
                       Integer status) {
    }

    record ApiResponse<T>(Integer code, String message, T data, Long timestamp) {
    }
}

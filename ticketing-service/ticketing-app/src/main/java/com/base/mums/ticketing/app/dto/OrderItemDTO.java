package com.base.mums.ticketing.app.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class OrderItemDTO {
    private Long id;
    private String ticketType;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subtotal;
}

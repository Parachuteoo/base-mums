package com.base.mums.reservation.app.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class TicketPriceConfigDTO {

    private Long id;
    private Long exhibitionId;
    private String ticketType;
    private BigDecimal price;
    private String description;
    private Integer status;
}

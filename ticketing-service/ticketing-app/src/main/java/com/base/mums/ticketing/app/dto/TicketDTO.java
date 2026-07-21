package com.base.mums.ticketing.app.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TicketDTO {
    private Long id;
    private Long exhibitionId;
    private Long slotId;
    private String ticketNo;
    private String ticketType;
    private BigDecimal price;
    private String verifyStatus;
    private LocalDateTime verifyTime;
    private String qrPayload;
}

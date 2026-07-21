package com.base.mums.ticketing.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketValidateDTO {
    private boolean valid;
    private Long ticketId;
    private Long userId;
    private String ticketNo;
    private String ticketType;
    private String verifyStatus;
    private Long exhibitionId;
    private Long slotId;
}

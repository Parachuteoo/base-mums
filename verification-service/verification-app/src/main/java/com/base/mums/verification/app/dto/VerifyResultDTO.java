package com.base.mums.verification.app.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VerifyResultDTO {
    private boolean success;
    private String ticketNo;
    private String ticketType;
    private String message;
    private Integer occupancyAfter;
}

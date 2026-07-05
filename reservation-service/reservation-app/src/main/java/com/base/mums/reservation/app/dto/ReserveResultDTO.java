package com.base.mums.reservation.app.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReserveResultDTO {

    private boolean success;
    private Long slotId;
    private Integer quantity;
    private String message;
    private Integer remainingAfter;
}

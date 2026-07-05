package com.base.mums.verification.app.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QrPayloadDTO {
    private String payload;
    private int expiresIn;
    private String ticketNo;
}

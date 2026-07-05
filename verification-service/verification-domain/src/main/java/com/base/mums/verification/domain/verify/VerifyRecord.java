package com.base.mums.verification.domain.verify;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyRecord {

    private Long id;
    private Long ticketId;
    private String ticketNo;
    private String deviceId;
    private Long operatorId;
    private String verifyStatus;
    private String failReason;
    private LocalDateTime createTime;
}

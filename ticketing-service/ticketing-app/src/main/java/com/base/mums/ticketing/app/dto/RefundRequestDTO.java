package com.base.mums.ticketing.app.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class RefundRequestDTO {
    private Long id;
    private Long orderId;
    private String orderNo;
    private Long orderUserId;
    private BigDecimal refundAmount;
    private String refundReason;
    private String refundStatus;
    private String transactionId;
    private List<Long> ticketIds;
    private Long applicantId;
    private Long reviewerId;
    private String reviewReason;
    private LocalDateTime reviewTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

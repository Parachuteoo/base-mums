package com.base.mums.ticketing.domain.refund;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundRecord {

    private Long id;
    private Long orderId;
    private String orderNo;
    private BigDecimal refundAmount;
    private String refundReason;
    private String refundStatus;
    private String transactionId;
    private String refundTicketIds;
    private Long operatorId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}

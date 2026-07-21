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
    private Long applicantId;
    private Long operatorId;
    private String reviewReason;
    private LocalDateTime reviewTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;

    public boolean isPending() {
        return RefundStatus.PENDING.name().equals(refundStatus);
    }

    public void startApproval(Long reviewerId, String reason) {
        requirePending();
        this.refundStatus = RefundStatus.PROCESSING.name();
        this.operatorId = reviewerId;
        this.reviewReason = reason;
        this.reviewTime = LocalDateTime.now();
    }

    public void complete(String refundTransactionId) {
        if (!RefundStatus.PROCESSING.name().equals(refundStatus)) {
            throw new IllegalStateException("退款申请未进入处理状态");
        }
        this.refundStatus = RefundStatus.SUCCESS.name();
        this.transactionId = refundTransactionId;
    }

    public void reject(Long reviewerId, String reason) {
        requirePending();
        this.refundStatus = RefundStatus.REJECTED.name();
        this.operatorId = reviewerId;
        this.reviewReason = reason;
        this.reviewTime = LocalDateTime.now();
    }

    private void requirePending() {
        if (!isPending()) {
            throw new IllegalStateException("退款申请已审核，不能重复处理");
        }
    }
}

package com.base.mums.ticketing.domain.order;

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
public class PaymentOrder {

    private Long id;
    private String orderNo;
    private Long userId;
    private Long exhibitionId;
    private Long slotId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private String couponCode;
    private String orderStatus;
    private String paymentMethod;
    private String transactionId;
    private LocalDateTime paidTime;
    private BigDecimal refundAmount;
    private Integer onsiteFlag;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;

    public boolean canPay() { return "UNPAID".equals(orderStatus); }
    public boolean isPaid() { return "PAID".equals(orderStatus) || "PARTIAL_REFUND".equals(orderStatus); }
    public boolean canRefund() { return isPaid(); }
    public boolean canCancel() { return "UNPAID".equals(orderStatus); }

    public void addRefundAmount(BigDecimal amount) {
        this.refundAmount = (this.refundAmount != null ? this.refundAmount : BigDecimal.ZERO).add(amount);
    }

    public void markAsOnsite() { this.onsiteFlag = 1; }

    public boolean isOnsite() { return onsiteFlag != null && onsiteFlag == 1; }
}

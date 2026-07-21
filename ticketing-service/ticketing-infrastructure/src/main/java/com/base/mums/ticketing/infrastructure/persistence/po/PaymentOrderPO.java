package com.base.mums.ticketing.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment_order")
public class PaymentOrderPO extends BaseEntity {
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
}

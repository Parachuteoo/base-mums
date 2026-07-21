package com.base.mums.ticketing.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("refund_record")
public class RefundRecordPO extends BaseEntity {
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
    private java.time.LocalDateTime reviewTime;
}

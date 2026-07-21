package com.base.mums.ticketing.app.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class ReconciliationReportDTO {
    private String date;
    private long totalOrders;
    private long paidOrders;
    private long unpaidOrders;
    private long refundedOrders;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal refundedAmount;
    private long totalRefunds;
    private BigDecimal totalRefundAmount;
    private BigDecimal netAmount;
}

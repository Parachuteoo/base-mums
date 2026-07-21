package com.base.mums.ticketing.app.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderDTO {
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
    private List<OrderItemDTO> items;
    private List<TicketDTO> tickets;
    private List<RefundRequestDTO> refundRequests;
}

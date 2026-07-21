package com.base.mums.ticketing.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class RefundCommand {
    @NotBlank(message = "订单号不能为空")
    private String orderNo;
    private List<Long> ticketIds;
    @NotBlank(message = "请填写退款原因")
    private String refundReason;
    private Long applicantId;
    private Long operatorId;
}

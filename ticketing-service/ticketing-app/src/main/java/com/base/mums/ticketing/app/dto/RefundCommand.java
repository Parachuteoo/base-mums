package com.base.mums.ticketing.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class RefundCommand {
    @NotBlank(message = "订单号不能为空")
    private String orderNo;
    private List<Long> ticketIds;
    private String refundReason;
    private Long operatorId;
}

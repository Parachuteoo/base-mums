package com.base.mums.ticketing.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PayOrderCommand {
    @NotBlank(message = "订单号不能为空")
    private String orderNo;
    private String paymentMethod = "WECHAT_PAY";
}

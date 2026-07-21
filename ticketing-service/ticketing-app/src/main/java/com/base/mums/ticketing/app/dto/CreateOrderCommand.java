package com.base.mums.ticketing.app.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderCommand {

    @NotNull(message = "展览ID不能为空")
    private Long exhibitionId;

    @NotNull(message = "时段ID不能为空")
    private Long slotId;

    private Long userId;

    @NotEmpty(message = "订单明细不能为空")
    private List<OrderItemLine> items;

    private String remark;

    private String couponCode;

    @Data
    public static class OrderItemLine {
        private String ticketType;
        private Integer quantity;
        /** 已废弃：服务端始终从 ticket_price_config 读取权威价格。 */
        private java.math.BigDecimal unitPrice;
    }
}

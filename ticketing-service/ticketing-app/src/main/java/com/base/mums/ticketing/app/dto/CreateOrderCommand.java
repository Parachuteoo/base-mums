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

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotEmpty(message = "订单明细不能为空")
    private List<OrderItemLine> items;

    private String remark;

    @Data
    public static class OrderItemLine {
        private String ticketType;
        private Integer quantity;
        private java.math.BigDecimal unitPrice; // null=从ticket_price_config读取
    }
}

package com.base.mums.ticketing.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_item")
public class OrderItemPO extends BaseEntity {
    private Long orderId;
    private String orderNo;
    private String ticketType;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subtotal;
}

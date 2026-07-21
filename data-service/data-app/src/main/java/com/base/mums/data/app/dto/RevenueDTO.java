package com.base.mums.data.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueDTO {

    private BigDecimal todayRevenue;
    private Long todayOrders;
    private Integer todayVisitors;
}

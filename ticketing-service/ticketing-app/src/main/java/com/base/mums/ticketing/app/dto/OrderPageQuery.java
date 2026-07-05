package com.base.mums.ticketing.app.dto;

import lombok.Data;

@Data
public class OrderPageQuery {
    private Long userId;
    private String orderStatus;
    private String startDate;
    private String endDate;
    private String keyword;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}

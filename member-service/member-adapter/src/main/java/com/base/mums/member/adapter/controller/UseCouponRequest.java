package com.base.mums.member.adapter.controller;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UseCouponRequest {

    private String couponCode;
    private String orderNo;
    private Long userId;
    private BigDecimal orderAmount;
}

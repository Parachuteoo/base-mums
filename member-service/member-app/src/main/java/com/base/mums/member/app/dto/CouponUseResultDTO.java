package com.base.mums.member.app.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CouponUseResultDTO {
    private String couponCode;
    private String couponName;
    private BigDecimal discountAmount;
}

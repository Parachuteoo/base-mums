package com.base.mums.member.app.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserCouponDTO {

    private Long id;
    private String couponCode;
    private String couponName;
    private java.math.BigDecimal discountValue;
    private String status;
    private LocalDateTime expireTime;
}

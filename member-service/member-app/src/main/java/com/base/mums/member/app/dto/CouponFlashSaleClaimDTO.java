package com.base.mums.member.app.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CouponFlashSaleClaimDTO {

    private Long flashSaleId;
    private Long couponId;
    private String couponCode;
    private int remainingStock;
    private LocalDateTime expireTime;
}

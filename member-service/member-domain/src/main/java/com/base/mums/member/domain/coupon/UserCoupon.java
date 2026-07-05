package com.base.mums.member.domain.coupon;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCoupon {

    private Long id;
    private Long userId;
    private Long templateId;
    private String couponCode;
    private String status;
    private String usedOrderNo;
    private LocalDateTime usedTime;
    private LocalDateTime expireTime;

    /** Whether this coupon is still usable (UNUSED and not expired). */
    public boolean canUse() {
        return "UNUSED".equals(status) && !isExpired();
    }

    /** Mark the coupon as used. */
    public void use() {
        if (!canUse()) {
            throw new IllegalStateException("Coupon cannot be used: status=" + status + ", expired=" + isExpired());
        }
        this.status = "USED";
        this.usedTime = LocalDateTime.now();
    }

    /** Check if the coupon has expired based on expireTime. */
    public boolean isExpired() {
        return expireTime != null && expireTime.isBefore(LocalDateTime.now());
    }
}

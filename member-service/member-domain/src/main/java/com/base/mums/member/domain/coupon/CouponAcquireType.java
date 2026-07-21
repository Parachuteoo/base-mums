package com.base.mums.member.domain.coupon;

/** The exclusive channel through which a coupon template can be acquired. */
public enum CouponAcquireType {
    POINTS,
    FLASH_SALE;

    public static CouponAcquireType fromNullable(CouponAcquireType value) {
        return value == null ? POINTS : value;
    }
}

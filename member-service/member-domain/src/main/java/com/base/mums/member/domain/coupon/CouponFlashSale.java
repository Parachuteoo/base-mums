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
public class CouponFlashSale {

    public static final String STATUS_UPCOMING = "UPCOMING";
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_SOLD_OUT = "SOLD_OUT";
    public static final String STATUS_ENDED = "ENDED";
    public static final String STATUS_OFFLINE = "OFFLINE";

    private Long id;
    private Long templateId;
    private String activityName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int totalStock;
    private int remainingStock;
    private int perUserLimit;
    private Integer status;
    private Integer version;

    public String resolveSaleStatus(LocalDateTime now) {
        if (status == null || status != 1) return STATUS_OFFLINE;
        if (!now.isBefore(endTime)) return STATUS_ENDED;
        if (now.isBefore(startTime)) return STATUS_UPCOMING;
        if (remainingStock <= 0) return STATUS_SOLD_OUT;
        return STATUS_ACTIVE;
    }
}

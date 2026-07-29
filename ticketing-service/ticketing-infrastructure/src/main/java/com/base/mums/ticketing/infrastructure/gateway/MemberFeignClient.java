package com.base.mums.ticketing.infrastructure.gateway;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;

/** 票务服务访问会员积分和优惠券能力的声明式客户端。 */
@FeignClient(
        name = "member-service",
        contextId = "ticketingMemberFeignClient",
        configuration = MemberFeignConfiguration.class)
public interface MemberFeignClient {

    @PostMapping("/api/member/earn-points")
    ApiResponse<Object> earnPoints(@RequestBody PointsMutationRequest request);

    @PostMapping("/api/member/reverse-points")
    ApiResponse<Void> reversePoints(@RequestBody PointsMutationRequest request);

    @PostMapping("/api/coupon/use")
    ApiResponse<CouponUseResult> useCoupon(@RequestBody CouponMutationRequest request);

    @PostMapping("/api/coupon/release")
    ApiResponse<Void> releaseCoupon(@RequestBody CouponMutationRequest request);

    record PointsMutationRequest(Long userId,
                                 Integer points,
                                 String type,
                                 String refId,
                                 String remark) {
    }

    record CouponMutationRequest(String couponCode,
                                 String orderNo,
                                 Long userId,
                                 BigDecimal orderAmount) {
    }

    record CouponUseResult(String couponCode, String couponName, BigDecimal discountAmount) {
    }

    record ApiResponse<T>(Integer code, String message, T data, Long timestamp) {
    }
}

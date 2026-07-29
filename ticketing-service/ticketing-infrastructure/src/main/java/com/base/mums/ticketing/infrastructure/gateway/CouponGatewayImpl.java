package com.base.mums.ticketing.infrastructure.gateway;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.ticketing.domain.gateway.CouponGateway;
import feign.FeignException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CouponGatewayImpl implements CouponGateway {

    private final MemberFeignClient memberClient;

    public CouponGatewayImpl(MemberFeignClient memberClient) {
        this.memberClient = memberClient;
    }

    @Override
    public BigDecimal useCoupon(Long userId, String couponCode,
                                String orderNo, BigDecimal orderAmount) {
        MemberFeignClient.CouponMutationRequest request =
                new MemberFeignClient.CouponMutationRequest(couponCode, orderNo, userId, orderAmount);
        try {
            MemberFeignClient.ApiResponse<MemberFeignClient.CouponUseResult> response =
                    memberClient.useCoupon(request);
            if (response == null || response.code() == null || response.code() != 200) {
                String message = response == null || response.message() == null
                        ? "优惠券使用失败"
                        : response.message();
                throw new BusinessException(400, message);
            }
            if (response.data() == null || response.data().discountAmount() == null) {
                throw new BusinessException(500, "优惠券服务返回的优惠金额无效");
            }
            return response.data().discountAmount();
        } catch (BusinessException exception) {
            throw exception;
        } catch (FeignException.BadRequest exception) {
            throw new BusinessException(400, "优惠券使用失败，请确认优惠券状态");
        } catch (FeignException exception) {
            throw new BusinessException(503, "会员服务暂时不可用，无法使用优惠券");
        }
    }

    @Override
    public void releaseCoupon(Long userId, String couponCode, String orderNo) {
        MemberFeignClient.CouponMutationRequest request =
                new MemberFeignClient.CouponMutationRequest(couponCode, orderNo, userId, null);
        try {
            MemberFeignClient.ApiResponse<Void> response = memberClient.releaseCoupon(request);
            if (response == null || response.code() == null || response.code() != 200) {
                String message = response == null || response.message() == null
                        ? "优惠券释放失败"
                        : response.message();
                throw new BusinessException(502, message);
            }
        } catch (BusinessException exception) {
            throw exception;
        } catch (FeignException exception) {
            throw new BusinessException(503, "会员服务暂时不可用，无法释放优惠券");
        }
    }
}

package com.base.mums.ticketing.infrastructure.gateway;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.ticketing.domain.gateway.MemberPointsGateway;
import feign.FeignException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class MemberPointsGatewayImpl implements MemberPointsGateway {

    private final MemberFeignClient memberClient;

    public MemberPointsGatewayImpl(MemberFeignClient memberClient) {
        this.memberClient = memberClient;
    }

    @Override
    public void earn(Long userId, BigDecimal amount, String orderNo) {
        call(userId, amount, orderNo, "PURCHASE", "购票获得积分", true);
    }

    @Override
    public void reverse(Long userId, BigDecimal amount, String orderNo) {
        call(userId, amount, orderNo, "PURCHASE_REFUND", "退款扣回购票积分", false);
    }

    private void call(Long userId, BigDecimal amount, String orderNo,
                      String type, String remark, boolean earn) {
        int points = amount == null ? 0 : amount.intValue();
        if (points <= 0) {
            return;
        }
        MemberFeignClient.PointsMutationRequest request =
                new MemberFeignClient.PointsMutationRequest(userId, points, type, orderNo, remark);
        try {
            MemberFeignClient.ApiResponse<?> response = earn
                    ? memberClient.earnPoints(request)
                    : memberClient.reversePoints(request);
            if (response == null || response.code() == null || response.code() != 200) {
                String message = response == null || response.message() == null
                        ? "会员积分服务未返回成功结果"
                        : response.message();
                throw new BusinessException(502, message);
            }
        } catch (BusinessException exception) {
            throw exception;
        } catch (FeignException exception) {
            throw new BusinessException(503, "会员积分服务暂不可用");
        }
    }
}

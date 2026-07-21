package com.base.mums.ticketing.infrastructure.gateway;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.ticketing.domain.gateway.CouponGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class CouponGatewayImpl implements CouponGateway {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String memberUrl;

    public CouponGatewayImpl(@Value("${member.service.url:http://localhost:8087}") String memberUrl) {
        this.memberUrl = memberUrl;
    }

    @Override
    @SuppressWarnings("unchecked")
    public BigDecimal useCoupon(Long userId, String couponCode, String orderNo, BigDecimal orderAmount) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("user_id", userId);
        request.put("coupon_code", couponCode);
        request.put("order_no", orderNo);
        request.put("order_amount", orderAmount);

        try {
            Map<String, Object> response = restTemplate.postForObject(
                    memberUrl + "/api/coupon/use",
                    new HttpEntity<>(request, ForwardedAuthHeaders.current()), Map.class);
            if (response == null) {
                throw new BusinessException(500, "优惠券服务未返回结果");
            }
            Number code = (Number) response.get("code");
            if (code == null || code.intValue() != 200) {
                throw new BusinessException(400, String.valueOf(response.getOrDefault("message", "优惠券使用失败")));
            }
            Map<String, Object> data = (Map<String, Object>) response.get("data");
            Object discountAmount = data != null
                    ? data.getOrDefault("discount_amount", data.get("discountAmount"))
                    : null;
            if (discountAmount == null) {
                throw new BusinessException(500, "优惠券服务返回的优惠金额无效");
            }
            return new BigDecimal(String.valueOf(discountAmount));
        } catch (BusinessException ex) {
            throw ex;
        } catch (HttpStatusCodeException ex) {
            throw new BusinessException(400, "优惠券使用失败，请确认优惠券状态");
        } catch (Exception ex) {
            throw new BusinessException(503, "会员服务暂时不可用，无法使用优惠券");
        }
    }

    @Override
    public void releaseCoupon(Long userId, String couponCode, String orderNo) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("user_id", userId);
        request.put("coupon_code", couponCode);
        request.put("order_no", orderNo);
        restTemplate.postForObject(memberUrl + "/api/coupon/release",
                new HttpEntity<>(request, ForwardedAuthHeaders.current()), Map.class);
    }
}

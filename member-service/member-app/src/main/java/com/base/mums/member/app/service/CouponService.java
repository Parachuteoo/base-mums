package com.base.mums.member.app.service;

import com.base.mums.member.app.dto.CouponTemplateCreateCommand;
import com.base.mums.member.app.dto.CouponTemplateDTO;
import com.base.mums.member.app.dto.CouponUseResultDTO;
import com.base.mums.member.app.dto.UserCouponDTO;
import com.base.mums.member.domain.coupon.CouponAcquireType;

import java.util.List;

public interface CouponService {

    CouponTemplateDTO createTemplate(CouponTemplateCreateCommand cmd);

    List<CouponTemplateDTO> listTemplates(CouponAcquireType acquireType);

    void deleteTemplate(Long templateId);

    UserCouponDTO exchangeCoupon(Long userId, Long templateId);

    List<UserCouponDTO> listUserCoupons(Long userId);

    CouponUseResultDTO useCoupon(Long userId, String couponCode, String orderNo, java.math.BigDecimal orderAmount);

    void releaseCoupon(Long userId, String couponCode, String orderNo);
}

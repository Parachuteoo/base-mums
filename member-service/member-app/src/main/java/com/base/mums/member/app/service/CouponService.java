package com.base.mums.member.app.service;

import com.base.mums.member.app.dto.CouponTemplateCreateCommand;
import com.base.mums.member.app.dto.CouponTemplateDTO;
import com.base.mums.member.app.dto.UserCouponDTO;

import java.util.List;

public interface CouponService {

    CouponTemplateDTO createTemplate(CouponTemplateCreateCommand cmd);

    List<CouponTemplateDTO> listTemplates();

    UserCouponDTO exchangeCoupon(Long userId, Long templateId);

    List<UserCouponDTO> listUserCoupons(Long userId);

    void useCoupon(String couponCode, String orderNo);
}

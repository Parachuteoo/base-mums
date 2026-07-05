package com.base.mums.member.adapter.controller;

import com.base.mums.common.core.constant.GlobalConstants;
import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresPermission;
import com.base.mums.member.app.dto.CouponTemplateCreateCommand;
import com.base.mums.member.app.dto.CouponTemplateDTO;
import com.base.mums.member.app.dto.ExchangeCouponCommand;
import com.base.mums.member.app.dto.UserCouponDTO;
import com.base.mums.member.app.service.CouponService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/coupon")
@Slf4j
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/templates")
    public Result<List<CouponTemplateDTO>> templates() {
        return Result.ok(couponService.listTemplates());
    }

    @PostMapping("/templates")
    @RequiresPermission("coupon:manage")
    public Result<CouponTemplateDTO> createTemplate(@RequestBody @Valid CouponTemplateCreateCommand command) {
        return Result.ok(couponService.createTemplate(command));
    }

    @PostMapping("/exchange")
    public Result<UserCouponDTO> exchange(@RequestBody @Valid ExchangeCouponCommand command,
                                          HttpServletRequest request) {
        String userIdHeader = request.getHeader(GlobalConstants.USER_ID_HEADER);
        Long userId = Long.valueOf(userIdHeader);
        return Result.ok(couponService.exchangeCoupon(userId, command.getTemplateId()));
    }

    @GetMapping("/my")
    public Result<List<UserCouponDTO>> my(HttpServletRequest request) {
        String userIdHeader = request.getHeader(GlobalConstants.USER_ID_HEADER);
        Long userId = Long.valueOf(userIdHeader);
        return Result.ok(couponService.listUserCoupons(userId));
    }

    @PostMapping("/use")
    public Result<Void> use(@RequestBody UseCouponRequest req) {
        couponService.useCoupon(req.getCouponCode(), req.getOrderNo());
        return Result.ok();
    }
}

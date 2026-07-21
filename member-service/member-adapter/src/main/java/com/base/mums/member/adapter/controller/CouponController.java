package com.base.mums.member.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresPermission;
import com.base.mums.common.security.context.UserContextHolder;
import com.base.mums.member.app.dto.CouponTemplateCreateCommand;
import com.base.mums.member.app.dto.CouponTemplateDTO;
import com.base.mums.member.app.dto.CouponUseResultDTO;
import com.base.mums.member.app.dto.ExchangeCouponCommand;
import com.base.mums.member.app.dto.UserCouponDTO;
import com.base.mums.member.app.service.CouponService;
import com.base.mums.member.domain.coupon.CouponAcquireType;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/coupon")
@Slf4j
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/templates")
    public Result<List<CouponTemplateDTO>> templates(
            @RequestParam(value = "acquire_type", required = false) CouponAcquireType acquireType) {
        return Result.ok(couponService.listTemplates(acquireType));
    }

    @PostMapping("/templates")
    @RequiresPermission("coupon:manage")
    public Result<CouponTemplateDTO> createTemplate(@RequestBody @Valid CouponTemplateCreateCommand command) {
        return Result.ok(couponService.createTemplate(command));
    }

    @DeleteMapping("/templates/{id}")
    @RequiresPermission("coupon:manage")
    public Result<Void> deleteTemplate(@PathVariable Long id) {
        couponService.deleteTemplate(id);
        return Result.ok();
    }

    @PostMapping("/exchange")
    public Result<UserCouponDTO> exchange(@RequestBody @Valid ExchangeCouponCommand command) {
        return Result.ok(couponService.exchangeCoupon(UserContextHolder.getCurrentUserId(), command.getTemplateId()));
    }

    @GetMapping("/my")
    public Result<List<UserCouponDTO>> my() {
        return Result.ok(couponService.listUserCoupons(UserContextHolder.getCurrentUserId()));
    }

    @GetMapping("/users/{userId}")
    @RequiresPermission("coupon:manage")
    public Result<List<UserCouponDTO>> userCoupons(@PathVariable Long userId) {
        return Result.ok(couponService.listUserCoupons(userId));
    }

    @PostMapping("/users/{userId}/exchange")
    @RequiresPermission("coupon:manage")
    public Result<UserCouponDTO> exchangeForUser(@PathVariable Long userId,
                                                  @RequestBody @Valid ExchangeCouponCommand command) {
        return Result.ok(couponService.exchangeCoupon(userId, command.getTemplateId()));
    }

    @PostMapping("/use")
    public Result<CouponUseResultDTO> use(@RequestBody UseCouponRequest req) {
        return Result.ok(couponService.useCoupon(
                req.getUserId(), req.getCouponCode(), req.getOrderNo(), req.getOrderAmount()));
    }

    @PostMapping("/release")
    public Result<Void> release(@RequestBody UseCouponRequest req) {
        couponService.releaseCoupon(req.getUserId(), req.getCouponCode(), req.getOrderNo());
        return Result.ok();
    }
}

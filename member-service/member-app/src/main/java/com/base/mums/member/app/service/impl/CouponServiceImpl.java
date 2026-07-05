package com.base.mums.member.app.service.impl;

import com.base.mums.member.app.assembler.CouponTemplateAssembler;
import com.base.mums.member.app.assembler.UserCouponAssembler;
import com.base.mums.member.app.dto.CouponTemplateCreateCommand;
import com.base.mums.member.app.dto.CouponTemplateDTO;
import com.base.mums.member.app.dto.UserCouponDTO;
import com.base.mums.member.app.service.CouponService;
import com.base.mums.member.domain.coupon.CouponTemplate;
import com.base.mums.member.domain.coupon.CouponTemplateRepository;
import com.base.mums.member.domain.coupon.UserCoupon;
import com.base.mums.member.domain.coupon.UserCouponRepository;
import com.base.mums.member.domain.member.Member;
import com.base.mums.member.domain.member.MemberRepository;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CouponServiceImpl implements CouponService {

    private final CouponTemplateRepository couponTemplateRepository;
    private final UserCouponRepository userCouponRepository;
    private final MemberRepository memberRepository;
    private final CouponTemplateAssembler couponTemplateAssembler;
    private final UserCouponAssembler userCouponAssembler;

    @Override
    public CouponTemplateDTO createTemplate(CouponTemplateCreateCommand cmd) {
        CouponTemplate template = couponTemplateAssembler.toDomain(cmd);
        template.setStatus(1);
        template = couponTemplateRepository.save(template);
        log.info("Coupon template created: id={}, name={}", template.getId(), template.getCouponName());
        return couponTemplateAssembler.toDTO(template);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponTemplateDTO> listTemplates() {
        List<CouponTemplate> templates = couponTemplateRepository.findAll();
        return couponTemplateAssembler.toDTOList(templates);
    }

    @Override
    public UserCouponDTO exchangeCoupon(Long userId, Long templateId) {
        // Validate template exists and is active
        CouponTemplate template = couponTemplateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST.getCode(), "Coupon template not found"));
        if (!template.isActive()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "Coupon template is not active");
        }

        // Validate member exists and has enough points
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.MEMBER_NOT_FOUND));
        if (!member.canSpend(template.getPointsRequired())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(),
                    "Insufficient points: need " + template.getPointsRequired()
                            + ", have " + member.getAvailablePoints());
        }

        // Deduct points
        member.spendPoints(template.getPointsRequired());
        memberRepository.updatePoints(userId, member.getTotalPoints(), member.getAvailablePoints());

        // Generate coupon code
        String couponCode = "CP" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();

        // Create user coupon with expiry
        UserCoupon userCoupon = UserCoupon.builder()
                .userId(userId)
                .templateId(templateId)
                .couponCode(couponCode)
                .status("UNUSED")
                .expireTime(LocalDateTime.now().plusDays(template.getValidDays()))
                .build();
        userCoupon = userCouponRepository.save(userCoupon);

        log.info("Member {} exchanged coupon {} from template {}", userId, couponCode, templateId);
        return userCouponAssembler.toDTO(userCoupon);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserCouponDTO> listUserCoupons(Long userId) {
        List<UserCoupon> coupons = userCouponRepository.findByUserId(userId);
        return userCouponAssembler.toDTOList(coupons);
    }

    @Override
    public void useCoupon(String couponCode, String orderNo) {
        UserCoupon coupon = userCouponRepository.findByCouponCode(couponCode)
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST.getCode(), "Coupon not found"));

        if (!coupon.canUse()) {
            if (coupon.isExpired()) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "Coupon has expired");
            }
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "Coupon status is " + coupon.getStatus());
        }

        coupon.use();
        coupon.setUsedOrderNo(orderNo);
        userCouponRepository.updateStatus(coupon.getId(), coupon.getStatus());

        log.info("Coupon {} used for order {}", couponCode, orderNo);
    }
}

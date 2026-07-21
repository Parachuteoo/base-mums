package com.base.mums.member.app.service.impl;

import com.base.mums.member.app.assembler.CouponTemplateAssembler;
import com.base.mums.member.app.assembler.UserCouponAssembler;
import com.base.mums.member.app.dto.CouponTemplateCreateCommand;
import com.base.mums.member.app.dto.CouponTemplateDTO;
import com.base.mums.member.app.dto.CouponUseResultDTO;
import com.base.mums.member.app.dto.UserCouponDTO;
import com.base.mums.member.app.service.CouponService;
import com.base.mums.member.domain.coupon.CouponTemplate;
import com.base.mums.member.domain.coupon.CouponAcquireType;
import com.base.mums.member.domain.coupon.CouponTemplateRepository;
import com.base.mums.member.domain.coupon.CouponFlashSaleRepository;
import com.base.mums.member.domain.coupon.UserCoupon;
import com.base.mums.member.domain.coupon.UserCouponRepository;
import com.base.mums.member.domain.member.Member;
import com.base.mums.member.domain.member.MemberRepository;
import com.base.mums.member.domain.point.PointRecord;
import com.base.mums.member.domain.point.PointRecordRepository;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CouponServiceImpl implements CouponService {

    private final CouponTemplateRepository couponTemplateRepository;
    private final CouponFlashSaleRepository couponFlashSaleRepository;
    private final UserCouponRepository userCouponRepository;
    private final MemberRepository memberRepository;
    private final PointRecordRepository pointRecordRepository;
    private final CouponTemplateAssembler couponTemplateAssembler;
    private final UserCouponAssembler userCouponAssembler;

    @Override
    public CouponTemplateDTO createTemplate(CouponTemplateCreateCommand cmd) {
        cmd.setAcquireType(CouponAcquireType.fromNullable(cmd.getAcquireType()));
        validateTemplate(cmd);
        CouponTemplate template = couponTemplateAssembler.toDomain(cmd);
        template.setStatus(1);
        template = couponTemplateRepository.save(template);
        log.info("Coupon template created: id={}, name={}", template.getId(), template.getCouponName());
        return couponTemplateAssembler.toDTO(template);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponTemplateDTO> listTemplates(CouponAcquireType acquireType) {
        List<CouponTemplate> templates = couponTemplateRepository.findAll();
        if (acquireType != null) {
            templates = templates.stream()
                    .filter(template -> CouponAcquireType.fromNullable(template.getAcquireType()) == acquireType)
                    .toList();
        }
        return couponTemplateAssembler.toDTOList(templates);
    }

    @Override
    public void deleteTemplate(Long templateId) {
        CouponTemplate template = couponTemplateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券模板不存在"));
        if (couponFlashSaleRepository.existsOpenByTemplateId(templateId, LocalDateTime.now())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该模板仍有关联的进行中或待开始秒杀活动，请先下架活动");
        }
        if (couponTemplateRepository.deleteById(template.getId()) != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券模板删除失败，请刷新后重试");
        }
        log.info("Coupon template archived: id={}, name={}", template.getId(), template.getCouponName());
    }

    private void validateTemplate(CouponTemplateCreateCommand cmd) {
        if (cmd.getCouponName() == null || cmd.getCouponName().isBlank()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券名称不能为空");
        }
        if (!"CASH".equalsIgnoreCase(cmd.getCouponType()) && !"FIXED".equalsIgnoreCase(cmd.getCouponType())
                && !"DISCOUNT".equalsIgnoreCase(cmd.getCouponType())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券类型只能为现金券或折扣券");
        }
        if (cmd.getDiscountValue() == null || cmd.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠值必须大于 0");
        }
        if ("DISCOUNT".equalsIgnoreCase(cmd.getCouponType())
                && cmd.getDiscountValue().compareTo(BigDecimal.ONE) >= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "折扣率必须大于 0 且小于 1，例如九折填写 0.9");
        }
        if (cmd.getMinAmount() == null || cmd.getMinAmount().compareTo(BigDecimal.ZERO) < 0
                || cmd.getPointsRequired() < 0 || cmd.getValidDays() < 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "使用门槛、兑换积分或有效天数不合法");
        }
        if (cmd.getAcquireType() == CouponAcquireType.POINTS && cmd.getPointsRequired() < 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "积分兑换券所需积分必须大于 0");
        }
        if (cmd.getAcquireType() == CouponAcquireType.FLASH_SALE && cmd.getPointsRequired() != 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "秒杀券不能配置兑换积分");
        }
    }

    @Override
    public UserCouponDTO exchangeCoupon(Long userId, Long templateId) {
        // Validate template exists and is active
        CouponTemplate template = couponTemplateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST.getCode(), "Coupon template not found"));
        if (!template.isActive()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券模板已停用");
        }
        if (!template.isPointsExchange()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该券为秒杀专用券，请前往限时秒杀活动领取");
        }

        // Validate member exists and has enough points
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.MEMBER_NOT_FOUND));
        if (!member.canSpend(template.getPointsRequired())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(),
                    "可用积分不足：需要 " + template.getPointsRequired()
                            + "，当前 " + member.getAvailablePoints());
        }

        // Conditional update prevents two concurrent exchanges from overspending the same points.
        if (memberRepository.spendAvailablePoints(userId, template.getPointsRequired()) != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "可用积分不足或积分余额已变化，请刷新后重试");
        }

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

        pointRecordRepository.save(PointRecord.builder()
                .userId(userId)
                .memberId(member.getId())
                .points(-template.getPointsRequired())
                .type("COUPON_EXCHANGE")
                .refId(String.valueOf(userCoupon.getId()))
                .remark("积分兑换：" + template.getCouponName())
                .createTime(LocalDateTime.now())
                .build());

        log.info("Member {} exchanged coupon {} from template {}", userId, couponCode, templateId);
        return toUserCouponDTO(userCoupon);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserCouponDTO> listUserCoupons(Long userId) {
        List<UserCoupon> coupons = userCouponRepository.findByUserId(userId);
        return coupons.stream().map(this::toUserCouponDTO).collect(Collectors.toList());
    }

    private UserCouponDTO toUserCouponDTO(UserCoupon coupon) {
        UserCouponDTO dto = userCouponAssembler.toDTO(coupon);
        couponTemplateRepository.findByIdIncludingDeleted(coupon.getTemplateId()).ifPresent(template -> {
            dto.setCouponName(template.getCouponName());
            dto.setCouponType(template.getCouponType());
            dto.setAcquireType(CouponAcquireType.fromNullable(template.getAcquireType()));
            dto.setDiscountValue(template.getDiscountValue());
            dto.setMinAmount(template.getMinAmount());
            dto.setMaxDiscount(template.getMaxDiscount());
        });
        return dto;
    }

    @Override
    public CouponUseResultDTO useCoupon(Long userId, String couponCode, String orderNo, BigDecimal orderAmount) {
        if (userId == null || couponCode == null || couponCode.isBlank() || orderNo == null || orderNo.isBlank()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券核销参数不完整");
        }
        UserCoupon coupon = userCouponRepository.findByCouponCode(couponCode)
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券不存在"));

        if (!userId.equals(coupon.getUserId())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该优惠券不属于当前用户");
        }

        if (!coupon.canUse()) {
            if (coupon.isExpired()) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券已过期");
            }
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券当前不可用：" + coupon.getStatus());
        }

        CouponTemplate template = couponTemplateRepository.findByIdIncludingDeleted(coupon.getTemplateId())
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券模板不存在"));
        if (!template.canApply(orderAmount)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(),
                    "订单金额未达到优惠券使用门槛：￥" + template.getMinAmount());
        }

        BigDecimal discountAmount = template.calculateDiscount(orderAmount);
        if (discountAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券优惠金额无效");
        }

        if (userCouponRepository.markUsedIfUnused(coupon.getId(), orderNo, LocalDateTime.now()) != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券已被使用、已过期或正在被其他订单占用");
        }

        log.info("Coupon {} used for order {}, discount={}", couponCode, orderNo, discountAmount);
        return CouponUseResultDTO.builder()
                .couponCode(couponCode)
                .couponName(template.getCouponName())
                .discountAmount(discountAmount)
                .build();
    }

    @Override
    public void releaseCoupon(Long userId, String couponCode, String orderNo) {
        if (userId == null || couponCode == null || couponCode.isBlank()
                || orderNo == null || orderNo.isBlank()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券释放参数不完整");
        }
        UserCoupon coupon = userCouponRepository.findByCouponCode(couponCode)
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券不存在"));
        if (!userId.equals(coupon.getUserId())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该优惠券不属于当前用户");
        }
        if ("UNUSED".equals(coupon.getStatus())) {
            return;
        }
        if (!"USED".equals(coupon.getStatus()) || !orderNo.equals(coupon.getUsedOrderNo())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券不能由该订单释放");
        }
        if (userCouponRepository.releaseIfUsedByOrder(coupon.getId(), orderNo) != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "优惠券释放失败，请刷新订单状态后重试");
        }
        log.info("Coupon {} released from order {}", couponCode, orderNo);
    }
}

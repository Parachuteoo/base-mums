package com.base.mums.member.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.member.app.dto.CouponFlashSaleClaimDTO;
import com.base.mums.member.app.dto.CouponFlashSaleCreateCommand;
import com.base.mums.member.app.dto.CouponFlashSaleDTO;
import com.base.mums.member.app.service.CouponFlashSaleService;
import com.base.mums.member.domain.coupon.CouponFlashSale;
import com.base.mums.member.domain.coupon.CouponFlashSaleRecordRepository;
import com.base.mums.member.domain.coupon.CouponFlashSaleRepository;
import com.base.mums.member.domain.coupon.CouponTemplate;
import com.base.mums.member.domain.coupon.CouponTemplateRepository;
import com.base.mums.member.domain.coupon.UserCoupon;
import com.base.mums.member.domain.coupon.UserCouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CouponFlashSaleServiceImpl implements CouponFlashSaleService {

    private final CouponFlashSaleRepository flashSaleRepository;
    private final CouponFlashSaleRecordRepository recordRepository;
    private final CouponTemplateRepository templateRepository;
    private final UserCouponRepository userCouponRepository;

    @Override
    public List<CouponFlashSaleDTO> listVisible() {
        LocalDateTime now = LocalDateTime.now();
        return flashSaleRepository.findVisible(now).stream()
                .map(flashSale -> toDTO(flashSale, now))
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<CouponFlashSaleDTO> listAll() {
        LocalDateTime now = LocalDateTime.now();
        return flashSaleRepository.findAll().stream()
                .map(flashSale -> toDTO(flashSale, now, true))
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    @Transactional
    public CouponFlashSaleClaimDTO claim(Long flashSaleId, Long userId) {
        LocalDateTime now = LocalDateTime.now();
        CouponFlashSale flashSale = findFlashSale(flashSaleId);
        String saleStatus = flashSale.resolveSaleStatus(now);
        if (!CouponFlashSale.STATUS_ACTIVE.equals(saleStatus)) {
            String message = switch (saleStatus) {
                case CouponFlashSale.STATUS_UPCOMING -> "活动尚未开始";
                case CouponFlashSale.STATUS_SOLD_OUT -> "优惠券已抢完";
                default -> "活动已结束或未发布";
            };
            throw badRequest(message);
        }

        if (!recordRepository.reserve(flashSaleId, userId, now)) {
            throw badRequest("每人限领一张，请勿重复领取");
        }
        if (flashSaleRepository.decrementStock(flashSaleId, now) != 1) {
            throw badRequest("优惠券已抢完");
        }

        CouponTemplate template = requireUsableTemplate(flashSale.getTemplateId());
        String couponCode = "FS" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 18).toUpperCase();
        LocalDateTime expireTime = now.plusDays(template.getValidDays());
        UserCoupon coupon = userCouponRepository.save(UserCoupon.builder()
                .userId(userId)
                .templateId(template.getId())
                .couponCode(couponCode)
                .status("UNUSED")
                .expireTime(expireTime)
                .build());
        recordRepository.attachCoupon(flashSaleId, userId, coupon.getId());
        CouponFlashSale updated = flashSaleRepository.findById(flashSaleId).orElse(flashSale);
        return CouponFlashSaleClaimDTO.builder()
                .flashSaleId(flashSaleId)
                .couponId(coupon.getId())
                .couponCode(couponCode)
                .remainingStock(updated.getRemainingStock())
                .expireTime(expireTime)
                .build();
    }

    @Override
    @Transactional
    public CouponFlashSaleDTO create(CouponFlashSaleCreateCommand command) {
        validateCommand(command);
        requireUsableTemplate(command.getTemplateId());
        CouponFlashSale saved = flashSaleRepository.save(fromCommand(null, command, 0));
        return toDTO(saved, LocalDateTime.now());
    }

    @Override
    @Transactional
    public CouponFlashSaleDTO update(Long flashSaleId, CouponFlashSaleCreateCommand command) {
        CouponFlashSale current = findFlashSale(flashSaleId);
        if (Integer.valueOf(1).equals(current.getStatus())) {
            throw badRequest("请先下架活动，再修改活动信息");
        }
        if (claimedCount(current) > 0) {
            throw badRequest("活动已有用户领取，只能归档，不能修改活动信息");
        }
        validateCommand(command);
        requireUsableTemplate(command.getTemplateId());
        CouponFlashSale updated = fromCommand(flashSaleId, command, current.getVersion());
        if (flashSaleRepository.updateDraft(updated) != 1) {
            throw badRequest("活动状态或领取记录已经变化，请刷新后重试");
        }
        return toDTO(findFlashSale(flashSaleId), LocalDateTime.now());
    }

    @Override
    @Transactional
    public void delete(Long flashSaleId) {
        CouponFlashSale current = findFlashSale(flashSaleId);
        if (Integer.valueOf(1).equals(current.getStatus())) {
            throw badRequest("请先下架活动，再删除草稿");
        }
        if (claimedCount(current) > 0) {
            throw badRequest("活动已有领取记录，不能删除，可保留为已归档状态");
        }
        if (flashSaleRepository.deleteById(flashSaleId) != 1) {
            throw badRequest("秒杀活动删除失败，请刷新后重试");
        }
    }

    @Override
    @Transactional
    public CouponFlashSaleDTO setStatus(Long flashSaleId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw badRequest("活动状态只能为 0 或 1");
        }
        CouponFlashSale flashSale = findFlashSale(flashSaleId);
        if (status == 1) {
            if (!flashSale.getEndTime().isAfter(LocalDateTime.now())) {
                throw badRequest("活动已经结束，请修改活动时间后再发布");
            }
            if (flashSale.getRemainingStock() <= 0) {
                throw badRequest("活动库存已领取完，不能重新发布");
            }
            requireUsableTemplate(flashSale.getTemplateId());
        }
        if (flashSaleRepository.updateStatus(flashSaleId, status) != 1) {
            throw badRequest("秒杀活动状态更新失败，请刷新后重试");
        }
        flashSale.setStatus(status);
        return toDTO(flashSale, LocalDateTime.now());
    }

    private CouponFlashSale fromCommand(Long id, CouponFlashSaleCreateCommand command, Integer version) {
        return CouponFlashSale.builder()
                .id(id)
                .templateId(command.getTemplateId())
                .activityName(command.getActivityName().trim())
                .startTime(command.getStartTime())
                .endTime(command.getEndTime())
                .totalStock(command.getTotalStock())
                .remainingStock(command.getTotalStock())
                .perUserLimit(1)
                .status(command.getStatus())
                .version(version == null ? 0 : version)
                .build();
    }

    private void validateCommand(CouponFlashSaleCreateCommand command) {
        if (command == null || command.getActivityName() == null || command.getActivityName().isBlank()) {
            throw badRequest("活动名称不能为空");
        }
        if (command.getStartTime() == null || command.getEndTime() == null
                || !command.getEndTime().isAfter(command.getStartTime())) {
            throw badRequest("结束时间必须晚于开始时间");
        }
        if (command.getTotalStock() < 1) {
            throw badRequest("活动库存必须大于 0");
        }
        if (command.getStatus() == null || (command.getStatus() != 0 && command.getStatus() != 1)) {
            throw badRequest("活动状态只能为草稿或发布");
        }
        if (command.getStatus() == 1 && !command.getEndTime().isAfter(LocalDateTime.now())) {
            throw badRequest("活动结束时间已过，不能直接发布");
        }
    }

    private CouponFlashSale findFlashSale(Long id) {
        return flashSaleRepository.findById(id)
                .orElseThrow(() -> badRequest("秒杀活动不存在"));
    }

    private CouponTemplate requireUsableTemplate(Long templateId) {
        CouponTemplate template = templateRepository.findById(templateId)
                .filter(CouponTemplate::isActive)
                .orElseThrow(() -> badRequest("优惠券模板不存在或已停用"));
        if (!template.isFlashSale()) {
            throw badRequest("该模板是积分兑换券，不能用于秒杀活动");
        }
        return template;
    }

    private int claimedCount(CouponFlashSale flashSale) {
        return Math.max(0, flashSale.getTotalStock() - flashSale.getRemainingStock());
    }

    private BusinessException badRequest(String message) {
        return new BusinessException(ResultCode.BAD_REQUEST.getCode(), message);
    }

    private CouponFlashSaleDTO toDTO(CouponFlashSale flashSale, LocalDateTime now) {
        return toDTO(flashSale, now, false);
    }

    private CouponFlashSaleDTO toDTO(CouponFlashSale flashSale, LocalDateTime now, boolean includeArchivedTemplate) {
        CouponTemplate template = (includeArchivedTemplate
                ? templateRepository.findByIdIncludingDeleted(flashSale.getTemplateId())
                : templateRepository.findById(flashSale.getTemplateId())).orElse(null);
        if (template == null) return null;
        return CouponFlashSaleDTO.builder()
                .id(flashSale.getId())
                .templateId(flashSale.getTemplateId())
                .activityName(flashSale.getActivityName())
                .startTime(flashSale.getStartTime())
                .endTime(flashSale.getEndTime())
                .totalStock(flashSale.getTotalStock())
                .remainingStock(flashSale.getRemainingStock())
                .perUserLimit(flashSale.getPerUserLimit())
                .status(flashSale.getStatus())
                .saleStatus(flashSale.resolveSaleStatus(now))
                .serverTime(now)
                .couponName(template.getCouponName())
                .couponType(template.getCouponType())
                .acquireType(template.getAcquireType())
                .discountValue(template.getDiscountValue())
                .minAmount(template.getMinAmount())
                .pointsRequired(template.getPointsRequired())
                .validDays(template.getValidDays())
                .build();
    }
}

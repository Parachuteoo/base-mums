package com.base.mums.member.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.member.app.dto.CouponFlashSaleClaimDTO;
import com.base.mums.member.app.dto.CouponFlashSaleCreateCommand;
import com.base.mums.member.app.dto.CouponFlashSaleDTO;
import com.base.mums.member.app.service.CouponFlashSaleService;
import com.base.mums.member.domain.coupon.CouponFlashSale;
import com.base.mums.member.domain.coupon.CouponFlashSaleInventoryGateway;
import com.base.mums.member.domain.coupon.CouponFlashSaleRecordRepository;
import com.base.mums.member.domain.coupon.CouponFlashSaleRepository;
import com.base.mums.member.domain.coupon.CouponTemplate;
import com.base.mums.member.domain.coupon.CouponTemplateRepository;
import com.base.mums.member.domain.coupon.UserCoupon;
import com.base.mums.member.domain.coupon.UserCouponRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CouponFlashSaleServiceImpl implements CouponFlashSaleService {

    private final CouponFlashSaleRepository flashSaleRepository;
    private final CouponFlashSaleRecordRepository recordRepository;
    private final CouponFlashSaleInventoryGateway inventoryGateway;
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
        if (userId == null) {
            throw badRequest("请先登录后再抢券");
        }

        LocalDateTime now = LocalDateTime.now();
        CouponFlashSaleInventoryGateway.ClaimResult redisResult =
                inventoryGateway.claim(flashSaleId, userId);

        // Redis 重启或 Key 过期后，以 MySQL 的剩余库存和领取记录重建快照。
        if (redisResult.status() == CouponFlashSaleInventoryGateway.ClaimStatus.CACHE_MISS) {
            CouponFlashSale snapshot = findFlashSale(flashSaleId);
            inventoryGateway.synchronize(snapshot, recordRepository.findClaimedUserIds(flashSaleId));
            redisResult = inventoryGateway.claim(flashSaleId, userId);
        }
        ensureRedisClaimSucceeded(redisResult);

        // @Transactional 只能回滚 MySQL；事务最终未提交时显式补偿 Redis。
        registerRedisCompensation(flashSaleId, userId);

        CouponFlashSale flashSale = findFlashSale(flashSaleId);

        if (!recordRepository.reserve(flashSaleId, userId, now)) {
            inventoryGateway.compensate(flashSaleId, userId);
            inventoryGateway.evict(flashSaleId);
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
        return CouponFlashSaleClaimDTO.builder()
                .flashSaleId(flashSaleId)
                .couponId(coupon.getId())
                .couponCode(couponCode)
                .remainingStock(Math.max(0, redisResult.remainingStock()))
                .expireTime(expireTime)
                .build();
    }

    @Override
    @Transactional
    public CouponFlashSaleDTO create(CouponFlashSaleCreateCommand command) {
        validateCommand(command);
        requireUsableTemplate(command.getTemplateId());
        CouponFlashSale saved = flashSaleRepository.save(fromCommand(null, command, 0));
        refreshCacheAfterCommit(saved);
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
        evictCacheAfterCommit(flashSaleId);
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
        evictCacheAfterCommit(flashSaleId);
    }

    @Override
    @Transactional
    public CouponFlashSaleDTO setStatus(Long flashSaleId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw badRequest("活动状态只能为 0 或 1");
        }
        CouponFlashSale flashSale = findFlashSale(flashSaleId);
        if (status == 0) {
            // 先关闭 Redis 入口，避免数据库下架过程中继续受理抢券。
            inventoryGateway.evict(flashSaleId);
        }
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
        if (status == 1) {
            refreshCacheAfterCommit(flashSale);
        } else {
            evictCacheAfterCommit(flashSaleId);
        }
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

    private void ensureRedisClaimSucceeded(CouponFlashSaleInventoryGateway.ClaimResult result) {
        if (result.isSuccess()) return;
        String message = switch (result.status()) {
            case SOLD_OUT -> "优惠券已抢完";
            case DUPLICATE -> "每人限领一张，请勿重复领取";
            case UPCOMING -> "活动尚未开始";
            case ENDED -> "活动已结束";
            case OFFLINE -> "活动尚未发布或已下架";
            case CACHE_MISS -> "秒杀库存初始化失败，请稍后重试";
            default -> "抢券失败，请稍后重试";
        };
        throw badRequest(message);
    }

    private void registerRedisCompensation(Long flashSaleId, Long userId) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            inventoryGateway.compensate(flashSaleId, userId);
            throw new IllegalStateException("秒杀领取必须在事务中执行");
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    inventoryGateway.compensate(flashSaleId, userId);
                }
            }
        });
    }

    private void refreshCacheAfterCommit(CouponFlashSale flashSale) {
        runAfterCommit(() -> {
            inventoryGateway.evict(flashSale.getId());
            if (Integer.valueOf(1).equals(flashSale.getStatus())) {
                inventoryGateway.synchronize(
                        flashSale,
                        recordRepository.findClaimedUserIds(flashSale.getId()));
            }
        });
    }

    private void evictCacheAfterCommit(Long flashSaleId) {
        runAfterCommit(() -> inventoryGateway.evict(flashSaleId));
    }

    private void runAfterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            action.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    action.run();
                } catch (RuntimeException exception) {
                    // 数据库已经提交，缓存失败时由下次 claim 的 CACHE_MISS 分支自动重建。
                    log.error("秒杀 Redis 缓存同步失败，将在下次请求时重建", exception);
                }
            }
        });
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
        int redisRemaining = redisRemainingOrFallback(flashSale);
        int remainingStock = redisRemaining >= 0 ? redisRemaining : flashSale.getRemainingStock();
        String saleStatus = flashSale.resolveSaleStatus(now);
        if (CouponFlashSale.STATUS_ACTIVE.equals(saleStatus) && remainingStock <= 0) {
            saleStatus = CouponFlashSale.STATUS_SOLD_OUT;
        }
        return CouponFlashSaleDTO.builder()
                .id(flashSale.getId())
                .templateId(flashSale.getTemplateId())
                .activityName(flashSale.getActivityName())
                .startTime(flashSale.getStartTime())
                .endTime(flashSale.getEndTime())
                .totalStock(flashSale.getTotalStock())
                .remainingStock(remainingStock)
                .perUserLimit(flashSale.getPerUserLimit())
                .status(flashSale.getStatus())
                .saleStatus(saleStatus)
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

    private int redisRemainingOrFallback(CouponFlashSale flashSale) {
        try {
            return inventoryGateway.getRemaining(flashSale.getId());
        } catch (RuntimeException exception) {
            // 活动展示可以降级到 MySQL；真正抢券仍然要求 Redis 可用，避免流量击穿数据库。
            log.warn("读取秒杀 Redis 库存失败，回退到 MySQL: activityId={}", flashSale.getId());
            return flashSale.getRemainingStock();
        }
    }
}

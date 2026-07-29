package com.base.mums.member.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.member.app.dto.CouponFlashSaleClaimDTO;
import com.base.mums.member.domain.coupon.CouponFlashSale;
import com.base.mums.member.domain.coupon.CouponFlashSaleInventoryGateway;
import com.base.mums.member.domain.coupon.CouponFlashSaleRecordRepository;
import com.base.mums.member.domain.coupon.CouponFlashSaleRepository;
import com.base.mums.member.domain.coupon.CouponAcquireType;
import com.base.mums.member.domain.coupon.CouponTemplate;
import com.base.mums.member.domain.coupon.CouponTemplateRepository;
import com.base.mums.member.domain.coupon.UserCoupon;
import com.base.mums.member.domain.coupon.UserCouponRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponFlashSaleServiceImplTest {

    @Mock
    private CouponFlashSaleRepository flashSaleRepository;
    @Mock
    private CouponFlashSaleRecordRepository recordRepository;
    @Mock
    private CouponFlashSaleInventoryGateway inventoryGateway;
    @Mock
    private CouponTemplateRepository templateRepository;
    @Mock
    private UserCouponRepository userCouponRepository;

    private CouponFlashSaleServiceImpl service;

    @BeforeEach
    void setUp() {
        TransactionSynchronizationManager.initSynchronization();
        service = new CouponFlashSaleServiceImpl(
                flashSaleRepository,
                recordRepository,
                inventoryGateway,
                templateRepository,
                userCouponRepository);
    }

    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void cacheMissShouldRebuildFromDatabaseThenPersistClaim() {
        long activityId = 101L;
        long userId = 202L;
        CouponFlashSale activity = activeActivity(activityId);
        CouponTemplate template = flashSaleTemplate(activity.getTemplateId());

        when(inventoryGateway.claim(activityId, userId))
                .thenReturn(new CouponFlashSaleInventoryGateway.ClaimResult(
                        CouponFlashSaleInventoryGateway.ClaimStatus.CACHE_MISS, -1))
                .thenReturn(new CouponFlashSaleInventoryGateway.ClaimResult(
                        CouponFlashSaleInventoryGateway.ClaimStatus.SUCCESS, 8));
        when(flashSaleRepository.findById(activityId)).thenReturn(Optional.of(activity));
        when(recordRepository.findClaimedUserIds(activityId)).thenReturn(List.of(301L));
        when(recordRepository.reserve(any(), any(), any())).thenReturn(true);
        when(flashSaleRepository.decrementStock(any(), any())).thenReturn(1);
        when(templateRepository.findById(activity.getTemplateId())).thenReturn(Optional.of(template));
        when(userCouponRepository.save(any())).thenAnswer(invocation -> {
            UserCoupon coupon = invocation.getArgument(0);
            coupon.setId(909L);
            return coupon;
        });

        CouponFlashSaleClaimDTO result = service.claim(activityId, userId);
        completeTransaction(TransactionSynchronization.STATUS_COMMITTED);

        assertEquals(909L, result.getCouponId());
        assertEquals(8, result.getRemainingStock());
        verify(inventoryGateway).synchronize(activity, List.of(301L));
        verify(inventoryGateway, times(2)).claim(activityId, userId);
        verify(inventoryGateway, never()).compensate(activityId, userId);
    }

    @Test
    void mysqlFailureShouldCompensateRedisAfterRollback() {
        long activityId = 102L;
        long userId = 203L;
        CouponFlashSale activity = activeActivity(activityId);

        when(inventoryGateway.claim(activityId, userId))
                .thenReturn(new CouponFlashSaleInventoryGateway.ClaimResult(
                        CouponFlashSaleInventoryGateway.ClaimStatus.SUCCESS, 0));
        when(flashSaleRepository.findById(activityId)).thenReturn(Optional.of(activity));
        when(recordRepository.reserve(any(), any(), any())).thenReturn(true);
        when(flashSaleRepository.decrementStock(any(), any())).thenReturn(0);

        assertThrows(BusinessException.class, () -> service.claim(activityId, userId));
        completeTransaction(TransactionSynchronization.STATUS_ROLLED_BACK);

        verify(inventoryGateway).compensate(activityId, userId);
        verify(userCouponRepository, never()).save(any());
    }

    private void completeTransaction(int status) {
        List<TransactionSynchronization> synchronizations =
                TransactionSynchronizationManager.getSynchronizations();
        synchronizations.forEach(synchronization -> synchronization.afterCompletion(status));
        TransactionSynchronizationManager.clearSynchronization();
    }

    private CouponFlashSale activeActivity(Long id) {
        return CouponFlashSale.builder()
                .id(id)
                .templateId(501L)
                .activityName("测试秒杀")
                .startTime(LocalDateTime.now().minusMinutes(5))
                .endTime(LocalDateTime.now().plusHours(1))
                .totalStock(10)
                .remainingStock(9)
                .perUserLimit(1)
                .status(1)
                .version(1)
                .build();
    }

    private CouponTemplate flashSaleTemplate(Long id) {
        return CouponTemplate.builder()
                .id(id)
                .couponName("测试秒杀券")
                .couponType("CASH")
                .acquireType(CouponAcquireType.FLASH_SALE)
                .discountValue(BigDecimal.TEN)
                .minAmount(BigDecimal.ZERO)
                .validDays(7)
                .status(1)
                .build();
    }
}

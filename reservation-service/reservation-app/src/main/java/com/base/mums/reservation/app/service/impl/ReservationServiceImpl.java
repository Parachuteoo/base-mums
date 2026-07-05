package com.base.mums.reservation.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.reservation.app.dto.ReserveCommand;
import com.base.mums.reservation.app.dto.ReserveResultDTO;
import com.base.mums.reservation.app.service.ReservationService;
import com.base.mums.reservation.domain.gateway.InventoryGateway;
import com.base.mums.reservation.domain.timeslot.TimeSlot;
import com.base.mums.reservation.domain.timeslot.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final InventoryGateway inventoryGateway;
    private final TimeSlotRepository timeSlotRepository;
    private final RedissonClient redissonClient;

    @Override
    @Transactional
    public ReserveResultDTO reserve(ReserveCommand cmd) {
        // 防御性校验
        if (cmd.getQuantity() == null || cmd.getQuantity() < 1) {
            return ReserveResultDTO.builder()
                    .success(false).slotId(cmd.getSlotId()).quantity(cmd.getQuantity())
                    .message("预约数量必须大于0").build();
        }

        TimeSlot slot = timeSlotRepository.findById(cmd.getSlotId())
                .orElseThrow(() -> new BusinessException(400, "时段不存在"));

        if (!slot.isEnabled()) {
            return ReserveResultDTO.builder()
                    .success(false).slotId(cmd.getSlotId()).quantity(cmd.getQuantity())
                    .message("该时段已关闭").build();
        }

        // Redisson 分布式锁防止超卖
        String lockKey = "reservation:lock:" + cmd.getSlotId();
        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (!lock.tryLock(3, 10, TimeUnit.SECONDS)) {
                return ReserveResultDTO.builder()
                        .success(false).slotId(cmd.getSlotId()).quantity(cmd.getQuantity())
                        .message("系统繁忙，请稍后重试").build();
            }

            // 确保 Redis 库存已初始化
            if (inventoryGateway.getRemaining(cmd.getSlotId()) < 0) {
                inventoryGateway.initSlot(cmd.getSlotId(), slot.getMaxCapacity());
            }

            // Lua 原子预扣
            boolean deducted = inventoryGateway.deduct(cmd.getSlotId(), cmd.getQuantity());
            if (!deducted) {
                int remaining = inventoryGateway.getRemaining(cmd.getSlotId());
                return ReserveResultDTO.builder()
                        .success(false).slotId(cmd.getSlotId()).quantity(cmd.getQuantity())
                        .message("库存不足，当前剩余: " + Math.max(0, remaining))
                        .remainingAfter(Math.max(0, remaining))
                        .build();
            }

            // 同步更新 MySQL 已预约数
            timeSlotRepository.incrementReservedCount(cmd.getSlotId(), cmd.getQuantity());

            int remaining = inventoryGateway.getRemaining(cmd.getSlotId());

            // 超 80% 预警
            if (inventoryGateway.isNearCapacity(cmd.getSlotId())) {
                log.warn("时段库存预警: slotId={}, 已超过80%容量", cmd.getSlotId());
            }

            log.info("预约预扣成功: slotId={}, userId={}, quantity={}, remaining={}",
                    cmd.getSlotId(), cmd.getUserId(), cmd.getQuantity(), remaining);

            return ReserveResultDTO.builder()
                    .success(true).slotId(cmd.getSlotId()).quantity(cmd.getQuantity())
                    .message("预约成功")
                    .remainingAfter(remaining)
                    .build();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ReserveResultDTO.builder()
                    .success(false).slotId(cmd.getSlotId()).quantity(cmd.getQuantity())
                    .message("系统异常").build();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    @Transactional
    public ReserveResultDTO cancel(Long slotId, int quantity) {
        TimeSlot slot = timeSlotRepository.findById(slotId).orElse(null);
        if (slot != null && quantity > slot.getReservedCount()) {
            return ReserveResultDTO.builder().success(false).slotId(slotId).quantity(quantity).message("取消数量超过已预约数").build();
        }
        if (quantity < 1) {
            return ReserveResultDTO.builder()
                    .success(false).slotId(slotId).quantity(quantity)
                    .message("取消数量必须大于0").build();
        }
        inventoryGateway.refund(slotId, quantity);
        timeSlotRepository.incrementReservedCount(slotId, -quantity);

        int remaining = inventoryGateway.getRemaining(slotId);
        log.info("预约取消，库存已回补: slotId={}, quantity={}, remaining={}",
                slotId, quantity, remaining);

        return ReserveResultDTO.builder()
                .success(true).slotId(slotId).quantity(quantity)
                .message("已取消")
                .remainingAfter(remaining)
                .build();
    }

    @Override
    @Transactional
    public void confirm(Long slotId, int quantity) {
        // 支付完成确认：已通过预扣保证库存一致性
        // 此处可扩展：写入 reservation 表、发送通知等
        log.info("预约确认: slotId={}, quantity={}", slotId, quantity);
    }
}

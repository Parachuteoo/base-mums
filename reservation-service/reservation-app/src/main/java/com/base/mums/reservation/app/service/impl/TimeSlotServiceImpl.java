package com.base.mums.reservation.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.reservation.app.assembler.TimeSlotAssembler;
import com.base.mums.reservation.app.dto.TimeSlotCreateCommand;
import com.base.mums.reservation.app.dto.TimeSlotDTO;
import com.base.mums.reservation.app.service.TimeSlotService;
import com.base.mums.reservation.domain.gateway.InventoryGateway;
import com.base.mums.reservation.domain.timeslot.TimeSlot;
import com.base.mums.reservation.domain.timeslot.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TimeSlotServiceImpl implements TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;
    private final InventoryGateway inventoryGateway;
    private final TimeSlotAssembler timeSlotAssembler;

    @Override
    public TimeSlotDTO create(TimeSlotCreateCommand cmd) {
        if (cmd.getEndTime().isBefore(cmd.getStartTime())) {
            throw new BusinessException(400, "结束时间不能早于开始时间");
        }

        TimeSlot timeSlot = timeSlotAssembler.toDomain(cmd);
        timeSlot.setReservedCount(0);
        timeSlot.setStatus(1);
        timeSlot = timeSlotRepository.save(timeSlot);

        // 初始化 Redis 库存
        inventoryGateway.initSlot(timeSlot.getId(), timeSlot.getMaxCapacity());

        log.info("时段创建成功: exhibitionId={}, date={}, {}-{}, capacity={}",
                cmd.getExhibitionId(), cmd.getSlotDate(),
                cmd.getStartTime(), cmd.getEndTime(), cmd.getMaxCapacity());

        return timeSlotAssembler.toDTO(timeSlot);
    }

    @Override
    public List<TimeSlotDTO> batchCreate(List<TimeSlotCreateCommand> commands) {
        List<TimeSlotDTO> results = new ArrayList<>();
        for (TimeSlotCreateCommand cmd : commands) {
            results.add(create(cmd));
        }
        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeSlotDTO> findByExhibition(Long exhibitionId) {
        List<TimeSlot> slots = timeSlotRepository.findByExhibitionId(exhibitionId);
        return timeSlotAssembler.toDTOList(slots);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeSlotDTO> findByExhibitionAndDate(Long exhibitionId, LocalDate date) {
        List<TimeSlot> slots = timeSlotRepository.findByExhibitionAndDate(exhibitionId, date);
        return timeSlotAssembler.toDTOList(slots);
    }

    @Override
    @Transactional(readOnly = true)
    public TimeSlotDTO findById(Long id) {
        TimeSlot slot = timeSlotRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "时段不存在"));
        return timeSlotAssembler.toDTO(slot);
    }

    @Override
    public void delete(Long id) {
        timeSlotRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "时段不存在"));
        timeSlotRepository.deleteById(id);
    }

    @Override
    public int getRemainingCapacity(Long slotId) {
        // 优先从 Redis 读取实时库存
        int redisRemaining = inventoryGateway.getRemaining(slotId);
        if (redisRemaining >= 0) {
            return redisRemaining;
        }
        // Redis 不存在时从 MySQL 读取并初始化
        TimeSlot slot = timeSlotRepository.findById(slotId)
                .orElseThrow(() -> new BusinessException(400, "时段不存在"));
        int remaining = slot.remainingCapacity();
        inventoryGateway.initSlot(slotId, slot.getMaxCapacity());
        return remaining;
    }
}

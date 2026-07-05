package com.base.mums.reservation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.reservation.domain.timeslot.TimeSlot;
import com.base.mums.reservation.domain.timeslot.TimeSlotRepository;
import com.base.mums.reservation.infrastructure.persistence.converter.TimeSlotConverter;
import com.base.mums.reservation.infrastructure.persistence.mapper.TimeSlotMapper;
import com.base.mums.reservation.infrastructure.persistence.po.TimeSlotPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TimeSlotRepositoryImpl implements TimeSlotRepository {

    private final TimeSlotMapper timeSlotMapper;
    private final TimeSlotConverter timeSlotConverter;

    @Override
    public TimeSlot save(TimeSlot timeSlot) {
        TimeSlotPO po = timeSlotConverter.toPO(timeSlot);
        if (po.getId() == null) {
            timeSlotMapper.insert(po);
            // po.getId() may still be null with BaseEntity inheritance
            if (po.getId() != null) {
                po = timeSlotMapper.selectById(po.getId());
            }
        } else {
            timeSlotMapper.updateById(po);
        }
        TimeSlot result = timeSlotConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) {
            result.setId(po.getId());
        }
        return result;
    }

    @Override
    public Optional<TimeSlot> findById(Long id) {
        TimeSlotPO po = timeSlotMapper.selectById(id);
        return Optional.ofNullable(timeSlotConverter.toDomain(po));
    }

    @Override
    public List<TimeSlot> findByExhibitionId(Long exhibitionId) {
        LambdaQueryWrapper<TimeSlotPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TimeSlotPO::getExhibitionId, exhibitionId);
        wrapper.orderByAsc(TimeSlotPO::getSlotDate, TimeSlotPO::getStartTime);
        List<TimeSlotPO> poList = timeSlotMapper.selectList(wrapper);
        return timeSlotConverter.toDomainList(poList);
    }

    @Override
    public List<TimeSlot> findByExhibitionAndDate(Long exhibitionId, LocalDate slotDate) {
        LambdaQueryWrapper<TimeSlotPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TimeSlotPO::getExhibitionId, exhibitionId);
        wrapper.eq(TimeSlotPO::getSlotDate, slotDate);
        wrapper.eq(TimeSlotPO::getStatus, 1);
        wrapper.orderByAsc(TimeSlotPO::getStartTime);
        List<TimeSlotPO> poList = timeSlotMapper.selectList(wrapper);
        return timeSlotConverter.toDomainList(poList);
    }

    @Override
    public int updateById(TimeSlot timeSlot) {
        TimeSlotPO po = timeSlotConverter.toPO(timeSlot);
        return timeSlotMapper.updateById(po);
    }

    @Override
    public int deleteById(Long id) {
        return timeSlotMapper.deleteById(id);
    }

    @Override
    public int incrementReservedCount(Long id, int delta) {
        return timeSlotMapper.incrementReservedCount(id, delta);
    }

    @Override
    public List<TimeSlot> batchSave(List<TimeSlot> timeSlots) {
        List<TimeSlotPO> poList = timeSlotConverter.toPOList(timeSlots);
        for (TimeSlotPO po : poList) {
            if (po.getId() == null) {
                timeSlotMapper.insert(po);
            po = timeSlotMapper.selectById(po.getId());
            } else {
                timeSlotMapper.updateById(po);
            }
        }
        return timeSlotConverter.toDomainList(poList);
    }
}

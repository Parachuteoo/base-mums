package com.base.mums.guide.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.guide.domain.schedule.GuideSchedule;
import com.base.mums.guide.domain.schedule.GuideScheduleRepository;
import com.base.mums.guide.infrastructure.persistence.converter.GuideScheduleConverter;
import com.base.mums.guide.infrastructure.persistence.mapper.GuideScheduleMapper;
import com.base.mums.guide.infrastructure.persistence.po.GuideSchedulePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GuideScheduleRepositoryImpl implements GuideScheduleRepository {

    private final GuideScheduleMapper guideScheduleMapper;
    private final GuideScheduleConverter guideScheduleConverter;

    @Override
    public GuideSchedule save(GuideSchedule schedule) {
        GuideSchedulePO po = guideScheduleConverter.toPO(schedule);
        if (po.getId() == null) {
            guideScheduleMapper.insert(po);
            po = guideScheduleMapper.selectById(po.getId());
        } else {
            guideScheduleMapper.updateById(po);
        }
        GuideSchedule result = guideScheduleConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) result.setId(po.getId());
        return result;
    }

    @Override
    public GuideSchedule findById(Long id) {
        GuideSchedulePO po = guideScheduleMapper.selectById(id);
        return guideScheduleConverter.toDomain(po);
    }

    @Override
    public List<GuideSchedule> findByGuideId(Long guideId) {
        LambdaQueryWrapper<GuideSchedulePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideSchedulePO::getGuideId, guideId);
        wrapper.orderByAsc(GuideSchedulePO::getScheduleDate, GuideSchedulePO::getStartTime);
        List<GuideSchedulePO> poList = guideScheduleMapper.selectList(wrapper);
        return guideScheduleConverter.toDomainList(poList);
    }

    @Override
    public List<GuideSchedule> findByDate(LocalDate scheduleDate) {
        LambdaQueryWrapper<GuideSchedulePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideSchedulePO::getScheduleDate, scheduleDate);
        List<GuideSchedulePO> poList = guideScheduleMapper.selectList(wrapper);
        return guideScheduleConverter.toDomainList(poList);
    }

    @Override
    public GuideSchedule findByGuideAndDate(Long guideId, LocalDate scheduleDate) {
        LambdaQueryWrapper<GuideSchedulePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideSchedulePO::getGuideId, guideId)
                .eq(GuideSchedulePO::getScheduleDate, scheduleDate);
        GuideSchedulePO po = guideScheduleMapper.selectOne(wrapper);
        return guideScheduleConverter.toDomain(po);
    }

    @Override
    public int updateById(GuideSchedule schedule) {
        GuideSchedulePO po = guideScheduleConverter.toPO(schedule);
        return guideScheduleMapper.updateById(po);
    }

    @Override
    public int deleteById(Long id) {
        return guideScheduleMapper.deleteById(id);
    }
}

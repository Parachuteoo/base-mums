package com.base.mums.guide.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.guide.app.assembler.GuideScheduleAssembler;
import com.base.mums.guide.app.dto.GuideScheduleCreateCommand;
import com.base.mums.guide.app.dto.GuideScheduleDTO;
import com.base.mums.guide.app.service.GuideScheduleService;
import com.base.mums.guide.domain.guide.GuideRepository;
import com.base.mums.guide.domain.schedule.GuideSchedule;
import com.base.mums.guide.domain.schedule.GuideScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class GuideScheduleServiceImpl implements GuideScheduleService {

    private final GuideScheduleRepository scheduleRepository;
    private final GuideRepository guideRepository;
    private final GuideScheduleAssembler scheduleAssembler;

    @Override
    public GuideScheduleDTO create(GuideScheduleCreateCommand cmd) {
        // Validate guide exists
        if (guideRepository.findById(cmd.getGuideId()) == null) {
            throw new BusinessException(400, "导游不存在");
        }

        // Validate time range
        if (cmd.getEndTime() != null && cmd.getStartTime() != null
                && !cmd.getEndTime().isAfter(cmd.getStartTime())) {
            throw new BusinessException(400, "结束时间必须晚于开始时间");
        }

        // Check duplicate schedule for same guide on same date
        GuideSchedule existing = scheduleRepository.findByGuideAndDate(cmd.getGuideId(), cmd.getScheduleDate());
        if (existing != null) {
            throw new BusinessException(400, "该导游在该日期已有排班");
        }

        GuideSchedule schedule = scheduleAssembler.toDomain(cmd);
        schedule.setStatus(1); // 默认启用
        schedule = scheduleRepository.save(schedule);
        log.info("排班创建成功: id={}, guideId={}, date={}", schedule.getId(), schedule.getGuideId(), schedule.getScheduleDate());
        return scheduleAssembler.toDTO(schedule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuideScheduleDTO> findByGuideId(Long guideId) {
        List<GuideSchedule> schedules = scheduleRepository.findByGuideId(guideId);
        return scheduleAssembler.toDTOList(schedules);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuideScheduleDTO> findByDate(LocalDate scheduleDate) {
        List<GuideSchedule> schedules = scheduleRepository.findByDate(scheduleDate);
        return scheduleAssembler.toDTOList(schedules);
    }

    @Override
    public void delete(Long id) {
        GuideSchedule schedule = scheduleRepository.findById(id);
        if (schedule == null) {
            throw new BusinessException(400, "排班不存在");
        }
        scheduleRepository.deleteById(id);
        log.info("排班已删除: id={}, guideId={}", id, schedule.getGuideId());
    }
}

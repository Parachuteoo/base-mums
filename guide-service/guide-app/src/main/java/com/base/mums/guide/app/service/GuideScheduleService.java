package com.base.mums.guide.app.service;

import com.base.mums.guide.app.dto.GuideScheduleCreateCommand;
import com.base.mums.guide.app.dto.GuideScheduleDTO;

import java.time.LocalDate;
import java.util.List;

public interface GuideScheduleService {

    GuideScheduleDTO create(GuideScheduleCreateCommand cmd);

    List<GuideScheduleDTO> findByGuideId(Long guideId);

    List<GuideScheduleDTO> findByDate(LocalDate scheduleDate);

    void delete(Long id);
}

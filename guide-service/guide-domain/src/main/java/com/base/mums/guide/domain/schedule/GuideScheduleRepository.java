package com.base.mums.guide.domain.schedule;

import java.time.LocalDate;
import java.util.List;

public interface GuideScheduleRepository {

    GuideSchedule save(GuideSchedule schedule);

    GuideSchedule findById(Long id);

    List<GuideSchedule> findByGuideId(Long guideId);

    List<GuideSchedule> findByDate(LocalDate scheduleDate);

    GuideSchedule findByGuideAndDate(Long guideId, LocalDate scheduleDate);

    int updateById(GuideSchedule schedule);

    int deleteById(Long id);
}

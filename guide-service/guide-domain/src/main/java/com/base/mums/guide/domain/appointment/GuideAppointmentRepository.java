package com.base.mums.guide.domain.appointment;

import java.time.LocalDate;
import java.util.List;

public interface GuideAppointmentRepository {

    GuideAppointment save(GuideAppointment appointment);

    GuideAppointment findById(Long id);

    List<GuideAppointment> findByUserId(Long userId);

    List<GuideAppointment> findByGuideId(Long guideId);

    List<GuideAppointment> findByDate(LocalDate appointDate);

    int updateStatus(Long id, String newStatus);

    int deleteById(Long id);
}

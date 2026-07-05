package com.base.mums.guide.app.service;

import com.base.mums.guide.app.dto.GuideAppointmentCreateCommand;
import com.base.mums.guide.app.dto.GuideAppointmentDTO;

import java.util.List;

public interface GuideAppointmentService {

    GuideAppointmentDTO create(GuideAppointmentCreateCommand cmd);

    List<GuideAppointmentDTO> findByUserId(Long userId);

    List<GuideAppointmentDTO> findByGuideId(Long guideId);

    GuideAppointmentDTO findById(Long id);

    GuideAppointmentDTO cancel(Long id);

    GuideAppointmentDTO complete(Long id);
}

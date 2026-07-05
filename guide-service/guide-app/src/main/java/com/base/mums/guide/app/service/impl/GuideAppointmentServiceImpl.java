package com.base.mums.guide.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.guide.app.assembler.GuideAppointmentAssembler;
import com.base.mums.guide.app.dto.GuideAppointmentCreateCommand;
import com.base.mums.guide.app.dto.GuideAppointmentDTO;
import com.base.mums.guide.app.service.GuideAppointmentService;
import com.base.mums.guide.domain.appointment.GuideAppointment;
import com.base.mums.guide.domain.appointment.GuideAppointmentRepository;
import com.base.mums.guide.domain.guide.GuideRepository;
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
public class GuideAppointmentServiceImpl implements GuideAppointmentService {

    private final GuideAppointmentRepository appointmentRepository;
    private final GuideRepository guideRepository;
    private final GuideScheduleRepository scheduleRepository;
    private final GuideAppointmentAssembler appointmentAssembler;

    @Override
    public GuideAppointmentDTO create(GuideAppointmentCreateCommand cmd) {
        // Validate guide exists and is active
        if (guideRepository.findById(cmd.getGuideId()) == null) {
            throw new BusinessException(400, "导游不存在");
        }

        // Validate schedule exists
        if (scheduleRepository.findById(cmd.getScheduleId()) == null) {
            throw new BusinessException(400, "排班不存在");
        }

        GuideAppointment appointment = appointmentAssembler.toDomain(cmd);
        appointment.setExhibitionId(cmd.getExhibitionId());
        appointment.setAppointDate(LocalDate.now());
        appointment.setAppointStatus(GuideAppointment.STATUS_CONFIRMED);
        appointment = appointmentRepository.save(appointment);
        log.info("预约创建成功: id={}, guideId={}, userId={}", appointment.getId(), appointment.getGuideId(), appointment.getUserId());
        return appointmentAssembler.toDTO(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuideAppointmentDTO> findByUserId(Long userId) {
        List<GuideAppointment> appointments = appointmentRepository.findByUserId(userId);
        return appointmentAssembler.toDTOList(appointments);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuideAppointmentDTO> findByGuideId(Long guideId) {
        List<GuideAppointment> appointments = appointmentRepository.findByGuideId(guideId);
        return appointmentAssembler.toDTOList(appointments);
    }

    @Override
    @Transactional(readOnly = true)
    public GuideAppointmentDTO findById(Long id) {
        GuideAppointment appointment = appointmentRepository.findById(id);
        if (appointment == null) {
            throw new BusinessException(400, "预约不存在");
        }
        return appointmentAssembler.toDTO(appointment);
    }

    @Override
    public GuideAppointmentDTO cancel(Long id) {
        GuideAppointment appointment = appointmentRepository.findById(id);
        if (appointment == null) {
            throw new BusinessException(400, "预约不存在");
        }

        if (!appointment.canCancel()) {
            throw new BusinessException(400, "当前状态不允许取消，仅已确认的预约可取消");
        }

        appointment.cancel();
        appointmentRepository.updateStatus(appointment.getId(), appointment.getAppointStatus());
        log.info("预约已取消: id={}", id);
        return appointmentAssembler.toDTO(appointment);
    }

    @Override
    public GuideAppointmentDTO complete(Long id) {
        GuideAppointment appointment = appointmentRepository.findById(id);
        if (appointment == null) {
            throw new BusinessException(400, "预约不存在");
        }

        if (!appointment.canComplete()) {
            throw new BusinessException(400, "当前状态不允许完成，仅已确认的预约可完成");
        }

        appointment.complete();
        appointmentRepository.updateStatus(appointment.getId(), appointment.getAppointStatus());
        log.info("预约已完成: id={}", id);
        return appointmentAssembler.toDTO(appointment);
    }
}

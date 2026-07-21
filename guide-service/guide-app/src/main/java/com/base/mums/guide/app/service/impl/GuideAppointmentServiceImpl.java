package com.base.mums.guide.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.guide.app.assembler.GuideAppointmentAssembler;
import com.base.mums.guide.app.dto.GuideAppointmentCreateCommand;
import com.base.mums.guide.app.dto.GuideAppointmentDTO;
import com.base.mums.guide.app.service.GuideAppointmentService;
import com.base.mums.guide.domain.appointment.GuideAppointment;
import com.base.mums.guide.domain.appointment.GuideAppointmentRepository;
import com.base.mums.guide.domain.guide.GuideRepository;
import com.base.mums.guide.domain.gateway.GuideAdmissionGateway;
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
public class GuideAppointmentServiceImpl implements GuideAppointmentService {
    private final GuideAppointmentRepository appointmentRepository;
    private final GuideRepository guideRepository;
    private final GuideScheduleRepository scheduleRepository;
    private final GuideAdmissionGateway admissionGateway;
    private final GuideAppointmentAssembler appointmentAssembler;

    @Override
    public GuideAppointmentDTO create(GuideAppointmentCreateCommand cmd) {
        if (cmd.getUserId() == null) throw new BusinessException(401, "请先登录");
        if (cmd.getExhibitionId() == null) throw new BusinessException(400, "请选择讲解所属展览");
        if (cmd.getTicketNo() == null || cmd.getTicketNo().isBlank()) {
            throw new BusinessException(400, "该讲解场次需要匹配的未使用门票");
        }
        if (guideRepository.findById(cmd.getGuideId()) == null) {
            throw new BusinessException(400, "讲解员不存在");
        }
        GuideSchedule schedule = scheduleRepository.findById(cmd.getScheduleId());
        if (schedule == null || !schedule.isActive()) {
            throw new BusinessException(400, "该排班不可预约");
        }
        if (!cmd.getGuideId().equals(schedule.getGuideId())) {
            throw new BusinessException(400, "排班与讲解员不匹配");
        }
        if (schedule.getScheduleDate() == null || schedule.getScheduleDate().isBefore(LocalDate.now())) {
            throw new BusinessException(400, "不能预约已过期的排班");
        }
        Long ticketId = admissionGateway.requireEligibleTicket(
                cmd.getTicketNo(), cmd.getUserId(), cmd.getExhibitionId(), schedule.getScheduleDate(),
                schedule.getStartTime(), schedule.getEndTime());
        boolean duplicated = appointmentRepository.findByUserId(cmd.getUserId()).stream()
                .anyMatch(item -> cmd.getScheduleId().equals(item.getScheduleId())
                        && GuideAppointment.STATUS_CONFIRMED.equals(item.getAppointStatus()));
        if (duplicated) throw new BusinessException(400, "您已预约该场讲解");

        GuideAppointment appointment = appointmentAssembler.toDomain(cmd);
        appointment.setExhibitionId(cmd.getExhibitionId());
        appointment.setTicketId(ticketId);
        appointment.setAppointDate(schedule.getScheduleDate());
        appointment.setAppointStatus(GuideAppointment.STATUS_CONFIRMED);
        appointment = appointmentRepository.save(appointment);
        log.info("Guide appointment created: id={}, guideId={}, userId={}",
                appointment.getId(), appointment.getGuideId(), appointment.getUserId());
        return appointmentAssembler.toDTO(appointment);
    }

    @Override @Transactional(readOnly = true)
    public List<GuideAppointmentDTO> findByUserId(Long userId) {
        return appointmentAssembler.toDTOList(appointmentRepository.findByUserId(userId));
    }

    @Override @Transactional(readOnly = true)
    public List<GuideAppointmentDTO> findByGuideId(Long guideId) {
        return appointmentAssembler.toDTOList(appointmentRepository.findByGuideId(guideId));
    }

    @Override @Transactional(readOnly = true)
    public GuideAppointmentDTO findById(Long id) {
        return appointmentAssembler.toDTO(requireAppointment(id));
    }

    @Override
    public GuideAppointmentDTO cancel(Long id) {
        GuideAppointment appointment = requireAppointment(id);
        if (!appointment.canCancel()) throw new BusinessException(400, "当前预约不能取消");
        appointment.cancel();
        appointmentRepository.updateStatus(id, appointment.getAppointStatus());
        return appointmentAssembler.toDTO(appointment);
    }

    @Override
    public GuideAppointmentDTO complete(Long id) {
        GuideAppointment appointment = requireAppointment(id);
        if (!appointment.canComplete()) throw new BusinessException(400, "当前预约不能完成");
        appointment.complete();
        appointmentRepository.updateStatus(id, appointment.getAppointStatus());
        return appointmentAssembler.toDTO(appointment);
    }

    private GuideAppointment requireAppointment(Long id) {
        GuideAppointment appointment = appointmentRepository.findById(id);
        if (appointment == null) throw new BusinessException(400, "预约不存在");
        return appointment;
    }
}

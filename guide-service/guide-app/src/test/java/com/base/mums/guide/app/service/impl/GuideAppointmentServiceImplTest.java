package com.base.mums.guide.app.service.impl;

import com.base.mums.guide.app.assembler.GuideAppointmentAssembler;
import com.base.mums.guide.app.dto.GuideAppointmentCreateCommand;
import com.base.mums.guide.app.dto.GuideAppointmentDTO;
import com.base.mums.guide.domain.appointment.GuideAppointment;
import com.base.mums.guide.domain.appointment.GuideAppointmentRepository;
import com.base.mums.guide.domain.gateway.GuideAdmissionGateway;
import com.base.mums.guide.domain.guide.Guide;
import com.base.mums.guide.domain.guide.GuideRepository;
import com.base.mums.guide.domain.schedule.GuideSchedule;
import com.base.mums.guide.domain.schedule.GuideScheduleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GuideAppointmentServiceImplTest {

    @Mock private GuideAppointmentRepository appointmentRepository;
    @Mock private GuideRepository guideRepository;
    @Mock private GuideScheduleRepository scheduleRepository;
    @Mock private GuideAdmissionGateway admissionGateway;
    @Mock private GuideAppointmentAssembler appointmentAssembler;

    @Test
    void createBindsEligibleTicketAndScheduleDate() {
        LocalDate scheduleDate = LocalDate.now().plusDays(2);
        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(11, 0);
        GuideAppointmentCreateCommand command = new GuideAppointmentCreateCommand();
        command.setUserId(10L);
        command.setGuideId(20L);
        command.setScheduleId(30L);
        command.setExhibitionId(40L);
        command.setTicketNo("TICKET-001");

        GuideSchedule schedule = GuideSchedule.builder().id(30L).guideId(20L)
                .scheduleDate(scheduleDate).startTime(startTime).endTime(endTime).status(1).build();
        GuideAppointment draft = GuideAppointment.builder().userId(10L).guideId(20L).scheduleId(30L).build();
        GuideAppointmentDTO result = GuideAppointmentDTO.builder().id(60L).ticketId(50L).build();

        when(guideRepository.findById(20L)).thenReturn(Guide.builder().id(20L).status(1).build());
        when(scheduleRepository.findById(30L)).thenReturn(schedule);
        when(admissionGateway.requireEligibleTicket("TICKET-001", 10L, 40L, scheduleDate, startTime, endTime))
                .thenReturn(50L);
        when(appointmentRepository.findByUserId(10L)).thenReturn(List.of());
        when(appointmentAssembler.toDomain(command)).thenReturn(draft);
        when(appointmentRepository.save(draft)).thenAnswer(invocation -> {
            GuideAppointment saved = invocation.getArgument(0);
            saved.setId(60L);
            return saved;
        });
        when(appointmentAssembler.toDTO(draft)).thenReturn(result);

        GuideAppointmentServiceImpl service = new GuideAppointmentServiceImpl(
                appointmentRepository, guideRepository, scheduleRepository, admissionGateway, appointmentAssembler);
        GuideAppointmentDTO created = service.create(command);

        ArgumentCaptor<GuideAppointment> captor = ArgumentCaptor.forClass(GuideAppointment.class);
        verify(appointmentRepository).save(captor.capture());
        assertThat(captor.getValue().getTicketId()).isEqualTo(50L);
        assertThat(captor.getValue().getExhibitionId()).isEqualTo(40L);
        assertThat(captor.getValue().getAppointDate()).isEqualTo(scheduleDate);
        assertThat(captor.getValue().getAppointStatus()).isEqualTo(GuideAppointment.STATUS_CONFIRMED);
        assertThat(created).isSameAs(result);
    }
}

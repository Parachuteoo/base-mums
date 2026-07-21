package com.base.mums.verification.app.service.impl;

import com.base.mums.verification.app.dto.VerifyCommand;
import com.base.mums.verification.app.dto.VerifyResultDTO;
import com.base.mums.verification.app.service.OccupancyService;
import com.base.mums.verification.domain.gateway.QrCodeGateway;
import com.base.mums.verification.domain.verify.VerifyRecordRepository;
import com.base.mums.verification.infrastructure.gateway.ReservationFeignClient;
import com.base.mums.verification.infrastructure.gateway.ReservationFeignClient.TimeSlotValidateDTO;
import com.base.mums.verification.infrastructure.gateway.TicketingFeignClient;
import com.base.mums.verification.infrastructure.gateway.TicketingFeignClient.TicketValidateDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VerificationServiceImplTest {

    @Mock private TicketingFeignClient ticketingFeignClient;
    @Mock private VerifyRecordRepository verifyRecordRepository;
    @Mock private QrCodeGateway qrCodeGateway;
    @Mock private OccupancyService occupancyService;
    @Mock private ReservationFeignClient reservationFeignClient;

    private VerificationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new VerificationServiceImpl(ticketingFeignClient, verifyRecordRepository,
                qrCodeGateway, occupancyService, reservationFeignClient);
        ReflectionTestUtils.setField(service, "allowedDeviceConfig", "GATE01,GATE02");
        ReflectionTestUtils.setField(service, "entryEarlyMinutes", 30L);
    }

    @Test
    void shouldRejectTicketFromAnotherExhibitionBeforeClaimingQr() {
        VerifyCommand command = new VerifyCommand();
        command.setQrPayload("signed-payload");
        command.setExhibitionId(100L);
        command.setDeviceId("GATE01");

        when(qrCodeGateway.validateQrPayload(anyString())).thenReturn(
                QrCodeGateway.QrValidateResult.builder().valid(true).ticketNo("T-1").build());
        TicketValidateDTO ticket = ticket(200L, 300L);
        when(ticketingFeignClient.validateTicket("T-1")).thenReturn(ticket);

        VerifyResultDTO result = service.verifyQrCode(command, 9L);

        assertFalse(result.isSuccess());
        assertEquals("该票不属于当前选择的展览", result.getMessage());
        verify(qrCodeGateway, never()).claimPayload(anyString());
        verify(ticketingFeignClient, never()).markVerified(anyString(), anyString());
    }

    @Test
    void shouldAcceptCurrentSlotIncludingThirtyMinuteEarlyWindow() {
        LocalDateTime now = LocalDateTime.of(2026, 7, 18, 9, 10);
        TicketValidateDTO ticket = ticket(100L, 300L);
        TimeSlotValidateDTO slot = slot(300L, 100L, now.toLocalDate(),
                LocalTime.of(9, 30), LocalTime.of(11, 0));

        assertNull(service.validateAdmissionWindow(ticket, slot, now));
    }

    @Test
    void shouldRejectEarlyAndExpiredAdmission() {
        LocalDate date = LocalDate.of(2026, 7, 18);
        TicketValidateDTO ticket = ticket(100L, 300L);
        TimeSlotValidateDTO slot = slot(300L, 100L, date, LocalTime.of(9, 30), LocalTime.of(11, 0));

        assertEquals("尚未到允许入馆时间",
                service.validateAdmissionWindow(ticket, slot, LocalDateTime.of(date, LocalTime.of(8, 59))));
        assertEquals("当前入馆时段已结束",
                service.validateAdmissionWindow(ticket, slot, LocalDateTime.of(date, LocalTime.of(11, 1))));
    }

    private TicketValidateDTO ticket(Long exhibitionId, Long slotId) {
        TicketValidateDTO dto = new TicketValidateDTO();
        dto.setValid(true);
        dto.setTicketId(1L);
        dto.setTicketNo("T-1");
        dto.setTicketType("ADULT");
        dto.setVerifyStatus("UNUSED");
        dto.setExhibitionId(exhibitionId);
        dto.setSlotId(slotId);
        return dto;
    }

    private TimeSlotValidateDTO slot(Long id, Long exhibitionId, LocalDate date,
                                     LocalTime start, LocalTime end) {
        TimeSlotValidateDTO dto = new TimeSlotValidateDTO();
        dto.setId(id);
        dto.setExhibitionId(exhibitionId);
        dto.setSlotDate(date);
        dto.setStartTime(start);
        dto.setEndTime(end);
        dto.setStatus(1);
        return dto;
    }
}

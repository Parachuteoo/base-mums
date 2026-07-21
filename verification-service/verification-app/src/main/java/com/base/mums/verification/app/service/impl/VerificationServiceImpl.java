package com.base.mums.verification.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.verification.app.dto.*;
import com.base.mums.verification.app.service.VerificationService;
import com.base.mums.verification.app.service.OccupancyService;
import com.base.mums.verification.domain.gateway.QrCodeGateway;
import com.base.mums.verification.domain.verify.VerifyRecord;
import com.base.mums.verification.domain.verify.VerifyRecordRepository;
import com.base.mums.verification.infrastructure.gateway.TicketingFeignClient;
import com.base.mums.verification.infrastructure.gateway.TicketingFeignClient.TicketValidateDTO;
import com.base.mums.verification.infrastructure.gateway.ReservationFeignClient;
import com.base.mums.verification.infrastructure.gateway.ReservationFeignClient.TimeSlotValidateDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class VerificationServiceImpl implements VerificationService {

    private final TicketingFeignClient ticketingFeignClient;
    private final VerifyRecordRepository verifyRecordRepository;
    private final QrCodeGateway qrCodeGateway;
    private final OccupancyService occupancyService;
    private final ReservationFeignClient reservationFeignClient;

    @Value("${verification.allowed-devices:GATE01}")
    private String allowedDeviceConfig;

    @Value("${verification.entry-early-minutes:30}")
    private long entryEarlyMinutes;

    @Override
    public VerifyResultDTO verifyQrCode(VerifyCommand cmd, Long operatorId) {
        requireTrustedContext(cmd.getDeviceId(), operatorId);
        // 1. Validate QR payload (HMAC + timestamp + anti-replay)
        QrCodeGateway.QrValidateResult qrResult = qrCodeGateway.validateQrPayload(cmd.getQrPayload());
        if (!qrResult.isValid()) {
            logVerifyRecord(null, "INVALID_QR", cmd.getDeviceId(), operatorId, "FAILED", qrResult.getMessage());
            return VerifyResultDTO.builder().success(false).message(qrResult.getMessage()).build();
        }

        // 2. Validate ticket via Feign (cross-service call to ticketing-service)
        TicketValidateDTO ticket = ticketingFeignClient.validateTicket(qrResult.getTicketNo());
        if (!ticket.isValid()) {
            logVerifyRecord(null, qrResult.getTicketNo(), cmd.getDeviceId(), operatorId, "FAILED", "票不存在");
            throw new BusinessException(400, "票不存在: " + qrResult.getTicketNo());
        }

        if (!ticket.getExhibitionId().equals(cmd.getExhibitionId())) {
            String failMsg = "该票不属于当前选择的展览";
            logVerifyRecord(ticket.getTicketId(), ticket.getTicketNo(), cmd.getDeviceId(), operatorId, "FAILED", failMsg);
            return failure(ticket, failMsg);
        }

        if (!"UNUSED".equals(ticket.getVerifyStatus())) {
            String failMsg = "USED".equals(ticket.getVerifyStatus()) ? "该票已核销" : "该票已退款";
            logVerifyRecord(ticket.getTicketId(), ticket.getTicketNo(), cmd.getDeviceId(), operatorId, "FAILED", failMsg);
            return failure(ticket, failMsg);
        }

        TimeSlotValidateDTO slot = reservationFeignClient.getTimeSlot(ticket.getSlotId());
        String admissionError = validateAdmissionWindow(ticket, slot, LocalDateTime.now());
        if (admissionError != null) {
            logVerifyRecord(ticket.getTicketId(), ticket.getTicketNo(), cmd.getDeviceId(), operatorId, "FAILED", admissionError);
            return failure(ticket, admissionError);
        }

        // 3. Redis 原子占位防止同一二维码并发重放。
        if (!qrCodeGateway.claimPayload(cmd.getQrPayload())) {
            String failMsg = "二维码已使用";
            logVerifyRecord(ticket.getTicketId(), ticket.getTicketNo(), cmd.getDeviceId(), operatorId, "DUPLICATE", failMsg);
            return failure(ticket, failMsg);
        }

        // 4. 先原子占用一个承载名额；票状态更新失败时立即回滚人数。
        String venue = "Default";
        int newCount = occupancyService.enter(ticket.getExhibitionId(), venue);

        // 5. MySQL 条件更新防止不同二维码并发核销同一张票。
        boolean marked;
        try {
            marked = ticketingFeignClient.markVerified(ticket.getTicketNo(), cmd.getDeviceId());
        } catch (RuntimeException e) {
            occupancyService.exit(ticket.getExhibitionId(), venue);
            throw e;
        }
        if (!marked) {
            occupancyService.exit(ticket.getExhibitionId(), venue);
            String failMsg = "该票已被其他设备核销";
            logVerifyRecord(ticket.getTicketId(), ticket.getTicketNo(), cmd.getDeviceId(), operatorId, "DUPLICATE", failMsg);
            return failure(ticket, failMsg);
        }

        // 6. Log verification success
        logVerifyRecord(ticket.getTicketId(), ticket.getTicketNo(), cmd.getDeviceId(), operatorId, "SUCCESS", null);

        log.info("Ticket verified: ticketNo={}, device={}, occupancy={}", ticket.getTicketNo(), cmd.getDeviceId(), newCount);
        return VerifyResultDTO.builder().success(true)
                .ticketNo(ticket.getTicketNo()).ticketType(ticket.getTicketType())
                .exhibitionId(ticket.getExhibitionId()).slotDate(slot.getSlotDate())
                .startTime(slot.getStartTime()).endTime(slot.getEndTime())
                .deviceId(cmd.getDeviceId())
                .message("核销成功").occupancyAfter(newCount).build();
    }

    @Override
    public VerifyResultDTO forceVerify(ForceVerifyCommand cmd, Long operatorId) {
        requireTrustedContext(cmd.getDeviceId(), operatorId);
        TicketValidateDTO ticket = ticketingFeignClient.validateTicket(cmd.getTicketNo());
        if (!ticket.isValid()) {
            logVerifyRecord(null, cmd.getTicketNo(), cmd.getDeviceId(), operatorId, "FAILED", "票不存在");
            throw new BusinessException(400, "票不存在: " + cmd.getTicketNo());
        }

        if (!ticket.getExhibitionId().equals(cmd.getExhibitionId())) {
            return failure(ticket, "该票不属于当前选择的展览");
        }

        if (!"UNUSED".equals(ticket.getVerifyStatus())) {
            String failMsg = "USED".equals(ticket.getVerifyStatus()) ? "该票已核销" : "该票已退款";
            logVerifyRecord(ticket.getTicketId(), ticket.getTicketNo(), cmd.getDeviceId(), operatorId, "DUPLICATE", failMsg);
            return failure(ticket, failMsg);
        }

        if (!ticketingFeignClient.markVerified(ticket.getTicketNo(), cmd.getDeviceId())) {
            return failure(ticket, "该票已被其他设备核销");
        }

        logVerifyRecord(ticket.getTicketId(), ticket.getTicketNo(), cmd.getDeviceId(), operatorId, "SUCCESS", "FORCE_VERIFY: " + cmd.getReason());

        String venue = "Default";
        int newCount = occupancyService.enter(ticket.getExhibitionId(), venue);

        return VerifyResultDTO.builder().success(true)
                .ticketNo(ticket.getTicketNo()).ticketType(ticket.getTicketType())
                .message("强制核销成功").occupancyAfter(newCount).build();
    }

    @Override
    public int registerExit(OccupancyExitCommand cmd, Long operatorId) {
        requireTrustedContext(cmd.getDeviceId(), operatorId);
        String venue = cmd.getVenue() == null || cmd.getVenue().isBlank() ? "Default" : cmd.getVenue().trim();
        int count = occupancyService.exit(cmd.getExhibitionId(), venue);
        log.info("Visitor exit registered: exhibition={}, venue={}, device={}, operator={}, occupancy={}",
                cmd.getExhibitionId(), venue, cmd.getDeviceId(), operatorId, count);
        return count;
    }

    String validateAdmissionWindow(TicketValidateDTO ticket, TimeSlotValidateDTO slot, LocalDateTime now) {
        if (ticket.getSlotId() == null || slot == null || slot.getId() == null) return "门票未关联有效入馆时段";
        if (!ticket.getExhibitionId().equals(slot.getExhibitionId())) return "门票展览与入馆时段不一致";
        if (!Integer.valueOf(1).equals(slot.getStatus())) return "该入馆时段已停用";
        LocalDateTime allowedFrom = LocalDateTime.of(slot.getSlotDate(), slot.getStartTime()).minusMinutes(entryEarlyMinutes);
        LocalDateTime allowedUntil = LocalDateTime.of(slot.getSlotDate(), slot.getEndTime());
        if (now.isBefore(allowedFrom)) return "尚未到允许入馆时间";
        if (now.isAfter(allowedUntil)) return "当前入馆时段已结束";
        return null;
    }

    private void requireTrustedContext(String deviceId, Long operatorId) {
        if (operatorId == null) throw new BusinessException(401, "无法识别当前操作员");
        Set<String> allowedDevices = Arrays.stream(allowedDeviceConfig.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toSet());
        if (!allowedDevices.contains(deviceId)) throw new BusinessException(403, "未登记的核销设备: " + deviceId);
    }

    private VerifyResultDTO failure(TicketValidateDTO ticket, String message) {
        return VerifyResultDTO.builder().success(false).ticketNo(ticket.getTicketNo())
                .ticketType(ticket.getTicketType()).exhibitionId(ticket.getExhibitionId())
                .message(message).build();
    }

    private void logVerifyRecord(Long ticketId, String ticketNo, String deviceId, Long operatorId, String status, String failReason) {
        VerifyRecord record = VerifyRecord.builder()
                .ticketId(ticketId).ticketNo(ticketNo != null ? ticketNo : "UNKNOWN")
                .deviceId(deviceId).operatorId(operatorId)
                .verifyStatus(status).failReason(failReason)
                .build();
        verifyRecordRepository.save(record);
    }
}

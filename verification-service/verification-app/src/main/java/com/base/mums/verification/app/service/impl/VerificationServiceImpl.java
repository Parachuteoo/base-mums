package com.base.mums.verification.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.ticketing.domain.ticket.Ticket;
import com.base.mums.ticketing.domain.ticket.TicketRepository;
import com.base.mums.verification.app.dto.*;
import com.base.mums.verification.app.service.VerificationService;
import com.base.mums.verification.domain.gateway.OccupancyGateway;
import com.base.mums.verification.domain.gateway.QrCodeGateway;
import com.base.mums.verification.domain.verify.VerifyRecord;
import com.base.mums.verification.domain.verify.VerifyRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class VerificationServiceImpl implements VerificationService {

    private final TicketRepository ticketRepository;
    private final VerifyRecordRepository verifyRecordRepository;
    private final QrCodeGateway qrCodeGateway;
    private final OccupancyGateway occupancyGateway;

    @Override
    public VerifyResultDTO verifyQrCode(VerifyCommand cmd) {
        // 1. Validate QR payload (HMAC + timestamp + anti-replay)
        QrCodeGateway.QrValidateResult qrResult = qrCodeGateway.validateQrPayload(cmd.getQrPayload());
        if (!qrResult.isValid()) {
            logVerifyRecord(null, "INVALID_QR", cmd.getDeviceId(), cmd.getOperatorId(), "FAILED", qrResult.getMessage());
            return VerifyResultDTO.builder().success(false).message(qrResult.getMessage()).build();
        }

        // 2. Find and validate ticket
        Ticket ticket = ticketRepository.findByTicketNo(qrResult.getTicketNo())
                .orElseThrow(() -> new BusinessException(400, "票不存在: " + qrResult.getTicketNo()));

        if (!ticket.canVerify()) {
            String failMsg = ticket.isUsed() ? "该票已核销" : "该票已退款";
            logVerifyRecord(ticket.getId(), ticket.getTicketNo(), cmd.getDeviceId(), cmd.getOperatorId(), "FAILED", failMsg);
            return VerifyResultDTO.builder().success(false).ticketNo(ticket.getTicketNo()).message(failMsg).build();
        }

        // 3. Mark ticket as used
        ticket.setVerifyStatus("USED");
        ticket.setVerifyDeviceId(cmd.getDeviceId());
        ticketRepository.save(ticket);

        // 4. Log verification success
        logVerifyRecord(ticket.getId(), ticket.getTicketNo(), cmd.getDeviceId(), cmd.getOperatorId(), "SUCCESS", null);

        // 5. Update occupancy
        String venue = "Default"; // Simplified: get from exhibition or config
        int newCount = occupancyGateway.increment(ticket.getExhibitionId(), venue);

        log.info("Ticket verified: ticketNo={}, device={}, occupancy={}", ticket.getTicketNo(), cmd.getDeviceId(), newCount);
        return VerifyResultDTO.builder().success(true)
                .ticketNo(ticket.getTicketNo()).ticketType(ticket.getTicketType())
                .message("核销成功").occupancyAfter(newCount).build();
    }

    @Override
    public VerifyResultDTO forceVerify(ForceVerifyCommand cmd) {
        Ticket ticket = ticketRepository.findByTicketNo(cmd.getTicketNo())
                .orElseThrow(() -> new BusinessException(400, "票不存在: " + cmd.getTicketNo()));

        if (!ticket.canVerify()) {
            String failMsg = ticket.isUsed() ? "该票已核销" : "该票已退款";
            logVerifyRecord(ticket.getId(), ticket.getTicketNo(), cmd.getDeviceId(), cmd.getOperatorId(), "DUPLICATE", failMsg);
            return VerifyResultDTO.builder().success(false).message(failMsg).ticketNo(ticket.getTicketNo()).build();
        }

        ticket.setVerifyStatus("USED");
        ticket.setVerifyDeviceId(cmd.getDeviceId());
        ticketRepository.save(ticket);

        logVerifyRecord(ticket.getId(), ticket.getTicketNo(), cmd.getDeviceId(), cmd.getOperatorId(), "SUCCESS", "FORCE_VERIFY: " + cmd.getReason());

        String venue = "Default";
        int newCount = occupancyGateway.increment(ticket.getExhibitionId(), venue);

        return VerifyResultDTO.builder().success(true)
                .ticketNo(ticket.getTicketNo()).ticketType(ticket.getTicketType())
                .message("强制核销成功").occupancyAfter(newCount).build();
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

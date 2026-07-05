package com.base.mums.verification.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.ticketing.domain.ticket.Ticket;
import com.base.mums.ticketing.domain.ticket.TicketRepository;
import com.base.mums.verification.app.dto.QrPayloadDTO;
import com.base.mums.verification.app.service.QrCodeService;
import com.base.mums.verification.domain.gateway.QrCodeGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QrCodeServiceImpl implements QrCodeService {

    private final TicketRepository ticketRepository;
    private final QrCodeGateway qrCodeGateway;

    @Override
    public QrPayloadDTO generateQrPayload(String ticketNo) {
        Ticket ticket = ticketRepository.findByTicketNo(ticketNo)
                .orElseThrow(() -> new BusinessException(400, "票不存在"));
        if (!ticket.canVerify()) {
            throw new BusinessException(400, "票状态不允许生成二维码");
        }
        String payload = qrCodeGateway.generateQrPayload(ticketNo);
        qrCodeGateway.cachePayload(ticketNo, payload, 30);
        return QrPayloadDTO.builder().payload(payload).expiresIn(30).ticketNo(ticketNo).build();
    }

    @Override
    public QrPayloadDTO refreshQrPayload(String ticketNo) {
        return generateQrPayload(ticketNo); // Same logic, just creates new payload
    }
}

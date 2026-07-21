package com.base.mums.verification.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.verification.app.dto.QrPayloadDTO;
import com.base.mums.verification.app.service.QrCodeService;
import com.base.mums.verification.domain.gateway.QrCodeGateway;
import com.base.mums.verification.infrastructure.gateway.TicketingFeignClient;
import com.base.mums.verification.infrastructure.gateway.TicketingFeignClient.TicketValidateDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QrCodeServiceImpl implements QrCodeService {

    private final TicketingFeignClient ticketingFeignClient;
    private final QrCodeGateway qrCodeGateway;

    @Override
    public QrPayloadDTO generateQrPayload(String ticketNo, Long userId) {
        TicketValidateDTO ticket = ticketingFeignClient.validateTicket(ticketNo);
        if (ticket == null || !ticket.isValid()) {
            throw new BusinessException(400, "票不存在或不可用");
        }
        if (!"UNUSED".equals(ticket.getVerifyStatus())) {
            throw new BusinessException(400, "票状态不允许生成二维码");
        }
        if (userId == null || !userId.equals(ticket.getUserId())) {
            throw new BusinessException(403, "无权生成其他用户门票的二维码");
        }
        String payload = qrCodeGateway.generateQrPayload(ticketNo);
        qrCodeGateway.cachePayload(ticketNo, payload, 30);
        return QrPayloadDTO.builder().payload(payload).expiresIn(30).ticketNo(ticketNo).build();
    }

    @Override
    public QrPayloadDTO refreshQrPayload(String ticketNo, Long userId) {
        return generateQrPayload(ticketNo, userId);
    }
}

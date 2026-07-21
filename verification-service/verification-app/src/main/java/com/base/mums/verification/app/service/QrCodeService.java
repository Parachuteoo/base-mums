package com.base.mums.verification.app.service;

import com.base.mums.verification.app.dto.QrPayloadDTO;

public interface QrCodeService {
    QrPayloadDTO generateQrPayload(String ticketNo, Long userId);
    QrPayloadDTO refreshQrPayload(String ticketNo, Long userId);
}

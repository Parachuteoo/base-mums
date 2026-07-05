package com.base.mums.verification.app.service;

import com.base.mums.verification.app.dto.QrPayloadDTO;

public interface QrCodeService {
    QrPayloadDTO generateQrPayload(String ticketNo);
    QrPayloadDTO refreshQrPayload(String ticketNo);
}

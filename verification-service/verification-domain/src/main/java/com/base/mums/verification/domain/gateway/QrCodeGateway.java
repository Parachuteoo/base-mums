package com.base.mums.verification.domain.gateway;

import lombok.Builder;
import lombok.Data;

public interface QrCodeGateway {

    @Data
    @Builder
    class QrValidateResult {
        private boolean valid;
        private String ticketNo;
        private String message;
    }

    /** 生成带 HMAC 签名的二维码 payload */
    String generateQrPayload(String ticketNo);

    /** 验证二维码 payload */
    QrValidateResult validateQrPayload(String payload);

    /** 原子占用二维码；同一载荷只允许一个核销请求成功占用。 */
    boolean claimPayload(String payload);

    /** 缓存二维码 payload（30s TTL，防重放） */
    void cachePayload(String ticketNo, String payload, int ttlSeconds);
}

package com.base.mums.verification.infrastructure.gateway;

import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import com.base.mums.verification.domain.gateway.QrCodeGateway;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class QrCodeGatewayImpl implements QrCodeGateway {

    private final RedissonClient redissonClient;
    private final String secretKey;

    public QrCodeGatewayImpl(RedissonClient redissonClient,
                              @Value("${qr.secret:MumsQrSecret2024!}") String secretKey) {
        this.redissonClient = redissonClient;
        this.secretKey = secretKey;
    }

    @Override
    public String generateQrPayload(String ticketNo) {
        long timestamp = System.currentTimeMillis() / 1000;
        String raw = "ticket_" + ticketNo + "_" + timestamp;
        String hmac = new HMac(HmacAlgorithm.HmacSHA256, secretKey.getBytes()).digestHex(raw);
        return raw + "_" + hmac;
    }

    @Override
    public QrValidateResult validateQrPayload(String payload) {
        try {
            String[] parts = payload.split("_", 4);
            if (parts.length != 4 || !"ticket".equals(parts[0])) {
                return QrValidateResult.builder().valid(false).message("无效的二维码格式").build();
            }
            String ticketNo = parts[1];
            long timestamp = Long.parseLong(parts[2]);

            // 30s 过期
            if ((System.currentTimeMillis() / 1000) - timestamp > 30) {
                return QrValidateResult.builder().valid(false).ticketNo(ticketNo).message("二维码已过期，请刷新").build();
            }

            // HMAC 校验
            String raw = "ticket_" + ticketNo + "_" + timestamp;
            String expectedHmac = new HMac(HmacAlgorithm.HmacSHA256, secretKey.getBytes()).digestHex(raw);
            if (!expectedHmac.equals(parts[3])) {
                return QrValidateResult.builder().valid(false).ticketNo(ticketNo).message("二维码校验失败").build();
            }

            // 防重放：同一个 ticket 的同一个 payload 只能验一次
            String replayKey = "qr:used:" + ticketNo + ":" + timestamp;
            if (redissonClient.getBucket(replayKey, StringCodec.INSTANCE).get() != null) {
                return QrValidateResult.builder().valid(false).ticketNo(ticketNo).message("二维码已使用").build();
            }
            redissonClient.getBucket(replayKey, StringCodec.INSTANCE).set("1", 60, TimeUnit.SECONDS);

            return QrValidateResult.builder().valid(true).ticketNo(ticketNo).build();
        } catch (Exception e) {
            return QrValidateResult.builder().valid(false).message("二维码解析失败").build();
        }
    }

    @Override
    public void cachePayload(String ticketNo, String payload, int ttlSeconds) {
        redissonClient.getBucket("qr:payload:" + ticketNo, StringCodec.INSTANCE).set(payload, ttlSeconds, TimeUnit.SECONDS);
    }
}

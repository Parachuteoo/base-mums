package com.base.mums.verification.infrastructure.gateway;

import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import cn.hutool.crypto.digest.DigestUtil;
import com.base.mums.verification.domain.gateway.QrCodeGateway;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class QrCodeGatewayImpl implements QrCodeGateway {

    private final RedissonClient redissonClient;
    private final String secretKey;

    public QrCodeGatewayImpl(RedissonClient redissonClient,
                              @Value("${qr.secret:}") String configuredSecret) {
        this.redissonClient = redissonClient;
        this.secretKey = resolveSecret(configuredSecret);
    }

    private String resolveSecret(String configuredSecret) {
        if (StringUtils.hasText(configuredSecret)) return configuredSecret;
        var bucket = redissonClient.<String>getBucket("verification:qr:signing-secret", StringCodec.INSTANCE);
        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        bucket.trySet(Base64.getEncoder().encodeToString(random));
        log.warn("MUMS_QR_SECRET 未设置，当前使用 Redis 中自动生成的共享签名密钥");
        return bucket.get();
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

            // 30s 过期，同时拒绝明显来自未来的时间戳。
            long ageSeconds = (System.currentTimeMillis() / 1000) - timestamp;
            if (ageSeconds > 30 || ageSeconds < -5) {
                return QrValidateResult.builder().valid(false).ticketNo(ticketNo).message("二维码已过期，请刷新").build();
            }

            // HMAC 校验
            String raw = "ticket_" + ticketNo + "_" + timestamp;
            String expectedHmac = new HMac(HmacAlgorithm.HmacSHA256, secretKey.getBytes()).digestHex(raw);
            if (!expectedHmac.equals(parts[3])) {
                return QrValidateResult.builder().valid(false).ticketNo(ticketNo).message("二维码校验失败").build();
            }

            return QrValidateResult.builder().valid(true).ticketNo(ticketNo).build();
        } catch (Exception e) {
            return QrValidateResult.builder().valid(false).message("二维码解析失败").build();
        }
    }

    @Override
    public boolean claimPayload(String payload) {
        String replayKey = "qr:used:" + DigestUtil.sha256Hex(payload);
        return redissonClient.getBucket(replayKey, StringCodec.INSTANCE)
                .trySet("1", 60, TimeUnit.SECONDS);
    }

    @Override
    public void cachePayload(String ticketNo, String payload, int ttlSeconds) {
        redissonClient.getBucket("qr:payload:" + ticketNo, StringCodec.INSTANCE).set(payload, ttlSeconds, TimeUnit.SECONDS);
    }
}

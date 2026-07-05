package com.base.mums.ticketing.infrastructure.gateway;

import com.base.mums.ticketing.domain.gateway.PaymentGateway;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class MockPaymentGatewayImpl implements PaymentGateway {

    private final RedissonClient redissonClient;
    private final long latencyMs;

    public MockPaymentGatewayImpl(RedissonClient redissonClient,
                                   @Value("${mock.payment.latency-ms:200}") long latencyMs) {
        this.redissonClient = redissonClient;
        this.latencyMs = latencyMs;
    }

    @Override
    public PaymentResponse createPayment(PaymentRequest request) {
        String idemKey = "payment:idem:" + request.getOrderNo();
        // 幂等：同一订单号重复支付返回相同结果
        Object cached = redissonClient.getBucket(idemKey, StringCodec.INSTANCE).get();
        if (cached != null) {
            String txId = cached.toString();
            log.info("Mock payment idempotent hit: {}", request.getOrderNo());
            return PaymentResponse.builder().success(true).transactionId(txId).message("OK (cached)").build();
        }

        try { Thread.sleep(latencyMs); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        String transactionId = "MOCK_WX_" + request.getOrderNo() + "_" + System.currentTimeMillis();
        redissonClient.getBucket(idemKey, StringCodec.INSTANCE).set(transactionId, 300, TimeUnit.SECONDS);
        log.info("Mock payment success: order={}, amount={}, txId={}", request.getOrderNo(), request.getAmount(), transactionId);
        return PaymentResponse.builder().success(true).transactionId(transactionId).message("OK").build();
    }

    @Override
    public RefundResponse createRefund(RefundRequest request) {
        String refundTxId = "MOCK_REFUND_" + request.getOrderNo() + "_" + System.currentTimeMillis();
        log.info("Mock refund success: order={}, amount={}, refundTxId={}", request.getOrderNo(), request.getRefundAmount(), refundTxId);
        return RefundResponse.builder().success(true).refundTransactionId(refundTxId).message("OK").build();
    }
}

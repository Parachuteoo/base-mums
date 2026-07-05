package com.base.mums.ticketing.domain.gateway;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

public interface PaymentGateway {

    @Data
    @Builder
    class PaymentRequest {
        private String orderNo;
        private BigDecimal amount;
        private String description;
    }

    @Data
    @Builder
    class PaymentResponse {
        private boolean success;
        private String transactionId;
        private String message;
    }

    @Data
    @Builder
    class RefundRequest {
        private String orderNo;
        private String transactionId;
        private BigDecimal refundAmount;
        private BigDecimal totalAmount;
        private String reason;
    }

    @Data
    @Builder
    class RefundResponse {
        private boolean success;
        private String refundTransactionId;
        private String message;
    }

    PaymentResponse createPayment(PaymentRequest request);

    RefundResponse createRefund(RefundRequest request);
}

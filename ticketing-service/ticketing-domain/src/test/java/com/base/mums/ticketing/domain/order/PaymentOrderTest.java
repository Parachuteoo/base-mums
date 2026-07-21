package com.base.mums.ticketing.domain.order;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PaymentOrder 支付订单领域实体")
class PaymentOrderTest {

    @Nested
    @DisplayName("canPay 是否可支付")
    class CanPayTests {

        @Test
        @DisplayName("UNPAID → true")
        void canPayWhenUnpaid() {
            PaymentOrder order = PaymentOrder.builder().orderStatus("UNPAID").build();
            assertThat(order.canPay()).isTrue();
        }

        @Test
        @DisplayName("PAID → false")
        void cannotPayWhenPaid() {
            PaymentOrder order = PaymentOrder.builder().orderStatus("PAID").build();
            assertThat(order.canPay()).isFalse();
        }
    }

    @Nested
    @DisplayName("isPaid 是否已支付")
    class IsPaidTests {

        @Test
        @DisplayName("PAID → true")
        void paidWhenPaid() {
            PaymentOrder order = PaymentOrder.builder().orderStatus("PAID").build();
            assertThat(order.isPaid()).isTrue();
        }

        @Test
        @DisplayName("PARTIAL_REFUND → true（视为已支付）")
        void partialRefundIsStillPaid() {
            PaymentOrder order = PaymentOrder.builder().orderStatus("PARTIAL_REFUND").build();
            assertThat(order.isPaid()).isTrue();
        }

        @Test
        @DisplayName("UNPAID → false")
        void unpaidIsNotPaid() {
            PaymentOrder order = PaymentOrder.builder().orderStatus("UNPAID").build();
            assertThat(order.isPaid()).isFalse();
        }
    }

    @Nested
    @DisplayName("canRefund 是否可退款")
    class CanRefundTests {

        @Test
        @DisplayName("PAID → true")
        void canRefundWhenPaid() {
            PaymentOrder order = PaymentOrder.builder().orderStatus("PAID").build();
            assertThat(order.canRefund()).isTrue();
        }

        @Test
        @DisplayName("PARTIAL_REFUND → true")
        void canRefundWhenPartialRefund() {
            PaymentOrder order = PaymentOrder.builder().orderStatus("PARTIAL_REFUND").build();
            assertThat(order.canRefund()).isTrue();
        }

        @Test
        @DisplayName("UNPAID → false")
        void cannotRefundWhenUnpaid() {
            PaymentOrder order = PaymentOrder.builder().orderStatus("UNPAID").build();
            assertThat(order.canRefund()).isFalse();
        }
    }

    @Nested
    @DisplayName("addRefundAmount 累加退款金额")
    class AddRefundAmountTests {

        @Test
        @DisplayName("累加退款金额")
        void accumulateRefund() {
            PaymentOrder order = PaymentOrder.builder().refundAmount(BigDecimal.valueOf(10)).build();
            order.addRefundAmount(BigDecimal.valueOf(20));
            assertThat(order.getRefundAmount()).isEqualByComparingTo("30");
        }

        @Test
        @DisplayName("初始为 null 时从 0 开始")
        void nullInitialRefundAmount() {
            PaymentOrder order = PaymentOrder.builder().build();
            order.addRefundAmount(BigDecimal.valueOf(15));
            assertThat(order.getRefundAmount()).isEqualByComparingTo("15");
        }
    }

    @Nested
    @DisplayName("isOnsite 是否现场")
    class IsOnsiteTests {

        @Test
        @DisplayName("onsiteFlag=1 → true")
        void onsite() {
            PaymentOrder order = PaymentOrder.builder().onsiteFlag(1).build();
            assertThat(order.isOnsite()).isTrue();
        }

        @Test
        @DisplayName("onsiteFlag=0 → false")
        void notOnsite() {
            PaymentOrder order = PaymentOrder.builder().onsiteFlag(0).build();
            assertThat(order.isOnsite()).isFalse();
        }

        @Test
        @DisplayName("标记现场订单后 onsiteFlag=1")
        void markAsOnsite() {
            PaymentOrder order = PaymentOrder.builder().onsiteFlag(0).build();
            order.markAsOnsite();
            assertThat(order.getOnsiteFlag()).isEqualTo(1);
            assertThat(order.isOnsite()).isTrue();
        }
    }
}

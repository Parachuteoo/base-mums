package com.base.mums.ticketing.domain.refund;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RefundRecordTest {

    @Test
    void pendingApplicationCanBeApprovedAndCompleted() {
        RefundRecord record = RefundRecord.builder().refundStatus("PENDING").build();

        record.startApproval(9L, "票券未使用，同意退款");
        record.complete("refund-transaction-1");

        assertThat(record.getRefundStatus()).isEqualTo("SUCCESS");
        assertThat(record.getOperatorId()).isEqualTo(9L);
        assertThat(record.getReviewTime()).isNotNull();
        assertThat(record.getTransactionId()).isEqualTo("refund-transaction-1");
    }

    @Test
    void rejectedApplicationCannotBeReviewedAgain() {
        RefundRecord record = RefundRecord.builder().refundStatus("PENDING").build();
        record.reject(8L, "门票已经核销");

        assertThat(record.getRefundStatus()).isEqualTo("REJECTED");
        assertThatThrownBy(() -> record.startApproval(9L, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("不能重复处理");
    }
}

package com.base.mums.ticketing.domain.ticket;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Ticket 票据领域实体")
class TicketTest {

    @Nested
    @DisplayName("canVerify 是否可核销")
    class CanVerifyTests {

        @Test
        @DisplayName("UNUSED → true")
        void canVerifyWhenUnused() {
            Ticket ticket = Ticket.builder().verifyStatus("UNUSED").build();
            assertThat(ticket.canVerify()).isTrue();
        }

        @Test
        @DisplayName("USED → false")
        void cannotVerifyWhenUsed() {
            Ticket ticket = Ticket.builder().verifyStatus("USED").build();
            assertThat(ticket.canVerify()).isFalse();
        }

        @Test
        @DisplayName("REFUNDED → false")
        void cannotVerifyWhenRefunded() {
            Ticket ticket = Ticket.builder().verifyStatus("REFUNDED").build();
            assertThat(ticket.canVerify()).isFalse();
        }
    }

    @Nested
    @DisplayName("isUsed 是否已使用")
    class IsUsedTests {

        @Test
        @DisplayName("USED → true")
        void used() {
            Ticket ticket = Ticket.builder().verifyStatus("USED").build();
            assertThat(ticket.isUsed()).isTrue();
        }

        @Test
        @DisplayName("UNUSED → false")
        void unused() {
            Ticket ticket = Ticket.builder().verifyStatus("UNUSED").build();
            assertThat(ticket.isUsed()).isFalse();
        }
    }

    @Nested
    @DisplayName("isRefunded 是否已退款")
    class IsRefundedTests {

        @Test
        @DisplayName("REFUNDED → true")
        void refunded() {
            Ticket ticket = Ticket.builder().verifyStatus("REFUNDED").build();
            assertThat(ticket.isRefunded()).isTrue();
        }

        @Test
        @DisplayName("UNUSED → false")
        void unusedNotRefunded() {
            Ticket ticket = Ticket.builder().verifyStatus("UNUSED").build();
            assertThat(ticket.isRefunded()).isFalse();
        }
    }
}

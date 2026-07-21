package com.base.mums.reservation.domain.ticket;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TicketPriceConfig 票价配置领域实体")
class TicketPriceConfigTest {

    @Nested
    @DisplayName("isFree 是否免费")
    class IsFreeTests {

        @Test
        @DisplayName("ticketType=FREE → true")
        void freeByType() {
            TicketPriceConfig config = TicketPriceConfig.builder()
                    .ticketType("FREE").price(BigDecimal.valueOf(50)).build();
            assertThat(config.isFree()).isTrue();
        }

        @Test
        @DisplayName("price=0 → true")
        void freeByZeroPrice() {
            TicketPriceConfig config = TicketPriceConfig.builder()
                    .ticketType("STANDARD").price(BigDecimal.ZERO).build();
            assertThat(config.isFree()).isTrue();
        }

        @Test
        @DisplayName("付费票 → false")
        void notFree() {
            TicketPriceConfig config = TicketPriceConfig.builder()
                    .ticketType("STANDARD").price(BigDecimal.valueOf(50)).build();
            assertThat(config.isFree()).isFalse();
        }
    }

    @Nested
    @DisplayName("isEnabled 是否启用")
    class IsEnabledTests {

        @Test
        @DisplayName("status=1 → true")
        void enabled() {
            TicketPriceConfig config = TicketPriceConfig.builder().status(1).build();
            assertThat(config.isEnabled()).isTrue();
        }

        @Test
        @DisplayName("status=null → false")
        void disabledWhenNull() {
            TicketPriceConfig config = TicketPriceConfig.builder().build();
            assertThat(config.isEnabled()).isFalse();
        }
    }
}

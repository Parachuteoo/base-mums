package com.base.mums.reservation.domain.timeslot;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TimeSlot 时段领域实体")
class TimeSlotTest {

    @Nested
    @DisplayName("remainingCapacity 剩余容量")
    class RemainingCapacityTests {

        @Test
        @DisplayName("max=100, reserved=30 → 70")
        void positiveRemaining() {
            TimeSlot slot = TimeSlot.builder().maxCapacity(100).reservedCount(30).build();
            assertThat(slot.remainingCapacity()).isEqualTo(70);
        }

        @Test
        @DisplayName("max=100, reserved=100 → 0")
        void zeroRemaining() {
            TimeSlot slot = TimeSlot.builder().maxCapacity(100).reservedCount(100).build();
            assertThat(slot.remainingCapacity()).isEqualTo(0);
        }

        @Test
        @DisplayName("reserved > max → 返回 0（不出现负数）")
        void clampedToZero() {
            TimeSlot slot = TimeSlot.builder().maxCapacity(50).reservedCount(60).build();
            assertThat(slot.remainingCapacity()).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("isFull 是否已满")
    class IsFullTests {

        @Test
        @DisplayName("reserved >= max → true")
        void fullWhenReservedEqualsMax() {
            TimeSlot slot = TimeSlot.builder().maxCapacity(50).reservedCount(50).build();
            assertThat(slot.isFull()).isTrue();
        }

        @Test
        @DisplayName("reserved < max → false")
        void notFull() {
            TimeSlot slot = TimeSlot.builder().maxCapacity(50).reservedCount(30).build();
            assertThat(slot.isFull()).isFalse();
        }
    }

    @Nested
    @DisplayName("isNearCapacity 超80%预警")
    class IsNearCapacityTests {

        @Test
        @DisplayName("80% → true")
        void nearAt80Percent() {
            TimeSlot slot = TimeSlot.builder().maxCapacity(100).reservedCount(80).build();
            assertThat(slot.isNearCapacity()).isTrue();
        }

        @Test
        @DisplayName("90% → true")
        void nearAt90Percent() {
            TimeSlot slot = TimeSlot.builder().maxCapacity(100).reservedCount(90).build();
            assertThat(slot.isNearCapacity()).isTrue();
        }

        @Test
        @DisplayName("50% → false")
        void notNearAt50Percent() {
            TimeSlot slot = TimeSlot.builder().maxCapacity(100).reservedCount(50).build();
            assertThat(slot.isNearCapacity()).isFalse();
        }

        @Test
        @DisplayName("maxCapacity=0 → false")
        void zeroMaxCapacityReturnsFalse() {
            TimeSlot slot = TimeSlot.builder().maxCapacity(0).reservedCount(0).build();
            assertThat(slot.isNearCapacity()).isFalse();
        }
    }

    @Nested
    @DisplayName("isEnabled 是否启用")
    class IsEnabledTests {

        @Test
        @DisplayName("status=1 → true")
        void enabled() {
            TimeSlot slot = TimeSlot.builder().status(1).build();
            assertThat(slot.isEnabled()).isTrue();
        }

        @Test
        @DisplayName("status=null → false")
        void disabledWhenNull() {
            TimeSlot slot = TimeSlot.builder().build();
            assertThat(slot.isEnabled()).isFalse();
        }

        @Test
        @DisplayName("status=0 → false")
        void disabledWhenZero() {
            TimeSlot slot = TimeSlot.builder().status(0).build();
            assertThat(slot.isEnabled()).isFalse();
        }
    }
}

package com.base.mums.guide.domain.appointment;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("GuideAppointment 导游预约领域实体（状态机）")
class GuideAppointmentTest {

    @Nested
    @DisplayName("canCancel 是否可取消")
    class CanCancelTests {

        @Test
        @DisplayName("CONFIRMED → true")
        void confirmedCanCancel() {
            GuideAppointment appt = GuideAppointment.builder().appointStatus("CONFIRMED").build();
            assertThat(appt.canCancel()).isTrue();
        }

        @Test
        @DisplayName("CANCELLED → false")
        void cancelledCannotCancel() {
            GuideAppointment appt = GuideAppointment.builder().appointStatus("CANCELLED").build();
            assertThat(appt.canCancel()).isFalse();
        }

        @Test
        @DisplayName("COMPLETED → false")
        void completedCannotCancel() {
            GuideAppointment appt = GuideAppointment.builder().appointStatus("COMPLETED").build();
            assertThat(appt.canCancel()).isFalse();
        }
    }

    @Nested
    @DisplayName("cancel 取消预约")
    class CancelTests {

        @Test
        @DisplayName("CONFIRMED → CANCELLED")
        void cancelConfirmed() {
            GuideAppointment appt = GuideAppointment.builder().appointStatus("CONFIRMED").build();
            appt.cancel();
            assertThat(appt.getAppointStatus()).isEqualTo("CANCELLED");
        }

        @Test
        @DisplayName("已取消 → 抛出 IllegalStateException")
        void cancelAlreadyCancelledThrows() {
            GuideAppointment appt = GuideAppointment.builder().appointStatus("CANCELLED").build();
            assertThatThrownBy(() -> appt.cancel())
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Only CONFIRMED");
        }

        @Test
        @DisplayName("已完成 → 抛出 IllegalStateException")
        void cancelCompletedThrows() {
            GuideAppointment appt = GuideAppointment.builder().appointStatus("COMPLETED").build();
            assertThatThrownBy(() -> appt.cancel())
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Only CONFIRMED");
        }
    }

    @Nested
    @DisplayName("canComplete 是否可完成")
    class CanCompleteTests {

        @Test
        @DisplayName("CONFIRMED → true")
        void confirmedCanComplete() {
            GuideAppointment appt = GuideAppointment.builder().appointStatus("CONFIRMED").build();
            assertThat(appt.canComplete()).isTrue();
        }

        @Test
        @DisplayName("CANCELLED → false")
        void cancelledCannotComplete() {
            GuideAppointment appt = GuideAppointment.builder().appointStatus("CANCELLED").build();
            assertThat(appt.canComplete()).isFalse();
        }
    }

    @Nested
    @DisplayName("complete 完成预约")
    class CompleteTests {

        @Test
        @DisplayName("CONFIRMED → COMPLETED")
        void completeConfirmed() {
            GuideAppointment appt = GuideAppointment.builder().appointStatus("CONFIRMED").build();
            appt.complete();
            assertThat(appt.getAppointStatus()).isEqualTo("COMPLETED");
        }

        @Test
        @DisplayName("已取消 → 抛出 IllegalStateException")
        void completeCancelledThrows() {
            GuideAppointment appt = GuideAppointment.builder().appointStatus("CANCELLED").build();
            assertThatThrownBy(() -> appt.complete())
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Only CONFIRMED");
        }
    }
}

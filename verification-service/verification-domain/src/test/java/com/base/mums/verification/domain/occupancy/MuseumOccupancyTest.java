package com.base.mums.verification.domain.occupancy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@DisplayName("MuseumOccupancy 博物馆客流领域实体")
class MuseumOccupancyTest {

    @Nested
    @DisplayName("canEnter 是否可进入")
    class CanEnterTests {

        @Test
        @DisplayName("current < max → true")
        void canEnter() {
            MuseumOccupancy occ = MuseumOccupancy.builder().currentCount(50).maxCapacity(100).build();
            assertThat(occ.canEnter()).isTrue();
        }

        @Test
        @DisplayName("current >= max → false")
        void cannotEnterWhenFull() {
            MuseumOccupancy occ = MuseumOccupancy.builder().currentCount(100).maxCapacity(100).build();
            assertThat(occ.canEnter()).isFalse();
        }
    }

    @Nested
    @DisplayName("isFull 是否已满")
    class IsFullTests {

        @Test
        @DisplayName("满员 → true")
        void full() {
            MuseumOccupancy occ = MuseumOccupancy.builder().currentCount(100).maxCapacity(100).build();
            assertThat(occ.isFull()).isTrue();
        }

        @Test
        @DisplayName("未满 → false")
        void notFull() {
            MuseumOccupancy occ = MuseumOccupancy.builder().currentCount(50).maxCapacity(100).build();
            assertThat(occ.isFull()).isFalse();
        }
    }

    @Nested
    @DisplayName("percentFull 客流百分比")
    class PercentFullTests {

        @Test
        @DisplayName("50/100 → 50.0%")
        void halfFull() {
            MuseumOccupancy occ = MuseumOccupancy.builder().currentCount(50).maxCapacity(100).build();
            assertThat(occ.percentFull()).isCloseTo(50.0, within(0.01));
        }

        @Test
        @DisplayName("0/100 → 0.0%")
        void empty() {
            MuseumOccupancy occ = MuseumOccupancy.builder().currentCount(0).maxCapacity(100).build();
            assertThat(occ.percentFull()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("maxCapacity=0 → 0.0%")
        void zeroMaxCapacity() {
            MuseumOccupancy occ = MuseumOccupancy.builder().currentCount(10).maxCapacity(0).build();
            assertThat(occ.percentFull()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("maxCapacity=null → 0.0%")
        void nullMaxCapacity() {
            MuseumOccupancy occ = MuseumOccupancy.builder().currentCount(10).build();
            assertThat(occ.percentFull()).isEqualTo(0.0);
        }
    }
}

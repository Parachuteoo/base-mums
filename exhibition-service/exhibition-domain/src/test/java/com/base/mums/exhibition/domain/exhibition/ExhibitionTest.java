package com.base.mums.exhibition.domain.exhibition;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Exhibition 展览领域实体")
class ExhibitionTest {

    @Nested
    @DisplayName("isPublishable (status=1)")
    class IsPublishableTests {

        @Test
        @DisplayName("status=1 → true")
        void publishableWhenStatus1() {
            Exhibition exhibition = Exhibition.builder().status(1).build();
            assertThat(exhibition.isPublishable()).isTrue();
        }

        @Test
        @DisplayName("status=0 → false")
        void notPublishableWhenDraft() {
            Exhibition exhibition = Exhibition.builder().status(0).build();
            assertThat(exhibition.isPublishable()).isFalse();
        }
    }

    @Nested
    @DisplayName("isClosed (status=2)")
    class IsClosedTests {

        @Test
        @DisplayName("status=2 → true")
        void closedWhenStatus2() {
            Exhibition exhibition = Exhibition.builder().status(2).build();
            assertThat(exhibition.isClosed()).isTrue();
        }

        @Test
        @DisplayName("status=1 → false")
        void notClosedWhenPublished() {
            Exhibition exhibition = Exhibition.builder().status(1).build();
            assertThat(exhibition.isClosed()).isFalse();
        }
    }

    @Nested
    @DisplayName("isDraft (status=0)")
    class IsDraftTests {

        @Test
        @DisplayName("status=0 → true")
        void draftWhenStatus0() {
            Exhibition exhibition = Exhibition.builder().status(0).build();
            assertThat(exhibition.isDraft()).isTrue();
        }

        @Test
        @DisplayName("status=1 → false")
        void notDraftWhenPublished() {
            Exhibition exhibition = Exhibition.builder().status(1).build();
            assertThat(exhibition.isDraft()).isFalse();
        }
    }
}

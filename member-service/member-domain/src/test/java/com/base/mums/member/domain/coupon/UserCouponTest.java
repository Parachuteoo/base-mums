package com.base.mums.member.domain.coupon;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("UserCoupon 用户优惠券领域实体")
class UserCouponTest {

    @Nested
    @DisplayName("canUse 判断是否可用")
    class CanUseTests {

        @Test
        @DisplayName("UNUSED 且未过期 → true")
        void canUseWhenUnusedAndNotExpired() {
            UserCoupon coupon = UserCoupon.builder()
                    .status("UNUSED")
                    .expireTime(LocalDateTime.now().plusDays(7))
                    .build();

            assertThat(coupon.canUse()).isTrue();
        }

        @Test
        @DisplayName("已过期 → false")
        void cannotUseWhenExpired() {
            UserCoupon coupon = UserCoupon.builder()
                    .status("UNUSED")
                    .expireTime(LocalDateTime.now().minusDays(1))
                    .build();

            assertThat(coupon.canUse()).isFalse();
        }

        @Test
        @DisplayName("status=USED → false")
        void cannotUseWhenUsed() {
            UserCoupon coupon = UserCoupon.builder()
                    .status("USED")
                    .expireTime(LocalDateTime.now().plusDays(7))
                    .build();

            assertThat(coupon.canUse()).isFalse();
        }

        @Test
        @DisplayName("无过期时间 → true（永不过期）")
        void canUseWhenNoExpiry() {
            UserCoupon coupon = UserCoupon.builder()
                    .status("UNUSED")
                    .build();

            assertThat(coupon.canUse()).isTrue();
        }
    }

    @Nested
    @DisplayName("use 使用优惠券")
    class UseTests {

        @Test
        @DisplayName("可用的优惠券 → 状态变为 USED，记录使用时间")
        void useMarksAsUsed() {
            UserCoupon coupon = UserCoupon.builder()
                    .status("UNUSED")
                    .expireTime(LocalDateTime.now().plusDays(7))
                    .build();

            coupon.use();

            assertThat(coupon.getStatus()).isEqualTo("USED");
            assertThat(coupon.getUsedTime()).isNotNull();
        }

        @Test
        @DisplayName("已使用 → 抛出 IllegalStateException")
        void useAlreadyUsedThrows() {
            UserCoupon coupon = UserCoupon.builder()
                    .status("USED")
                    .expireTime(LocalDateTime.now().plusDays(7))
                    .build();

            assertThatThrownBy(() -> coupon.use())
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Coupon cannot be used");
        }

        @Test
        @DisplayName("已过期 → 抛出 IllegalStateException")
        void useExpiredThrows() {
            UserCoupon coupon = UserCoupon.builder()
                    .status("UNUSED")
                    .expireTime(LocalDateTime.now().minusDays(1))
                    .build();

            assertThatThrownBy(() -> coupon.use())
                    .isInstanceOf(IllegalStateException.class);
        }
    }

    @Nested
    @DisplayName("isExpired 判断是否过期")
    class IsExpiredTests {

        @Test
        @DisplayName("过期时间在过去 → true")
        void expiredInPast() {
            UserCoupon coupon = UserCoupon.builder()
                    .expireTime(LocalDateTime.now().minusHours(1))
                    .build();

            assertThat(coupon.isExpired()).isTrue();
        }

        @Test
        @DisplayName("过期时间在未来 → false")
        void notExpiredInFuture() {
            UserCoupon coupon = UserCoupon.builder()
                    .expireTime(LocalDateTime.now().plusDays(30))
                    .build();

            assertThat(coupon.isExpired()).isFalse();
        }

        @Test
        @DisplayName("无过期时间 → false")
        void notExpiredWhenNull() {
            UserCoupon coupon = UserCoupon.builder().build();

            assertThat(coupon.isExpired()).isFalse();
        }
    }
}

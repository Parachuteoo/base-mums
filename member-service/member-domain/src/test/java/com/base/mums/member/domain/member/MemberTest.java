package com.base.mums.member.domain.member;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Member 会员领域实体")
class MemberTest {

    @Nested
    @DisplayName("earnPoints 赚取积分")
    class EarnPointsTests {

        @Test
        @DisplayName("正数积分 → totalPoints 和 availablePoints 同步增加")
        void earnIncreasesBothPoints() {
            Member member = Member.builder().totalPoints(100).availablePoints(100).build();
            member.earnPoints(50);

            assertThat(member.getTotalPoints()).isEqualTo(150);
            assertThat(member.getAvailablePoints()).isEqualTo(150);
        }

        @Test
        @DisplayName("amount=0 → 抛出 IllegalArgumentException")
        void zeroAmountThrows() {
            Member member = new Member();
            assertThatThrownBy(() -> member.earnPoints(0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("positive");
        }

        @Test
        @DisplayName("amount<0 → 抛出 IllegalArgumentException")
        void negativeAmountThrows() {
            Member member = new Member();
            assertThatThrownBy(() -> member.earnPoints(-10))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("positive");
        }
    }

    @Nested
    @DisplayName("spendPoints 消费积分")
    class SpendPointsTests {

        @Test
        @DisplayName("余额充足 → availablePoints 减少，totalPoints 不变")
        void spendDeductsAvailablePoints() {
            Member member = Member.builder().totalPoints(200).availablePoints(100).build();
            member.spendPoints(30);

            assertThat(member.getAvailablePoints()).isEqualTo(70);
            assertThat(member.getTotalPoints()).isEqualTo(200);
        }

        @Test
        @DisplayName("余额不足 → 抛出 IllegalStateException")
        void insufficientPointsThrows() {
            Member member = Member.builder().availablePoints(10).build();
            assertThatThrownBy(() -> member.spendPoints(50))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Insufficient");
        }

        @Test
        @DisplayName("amount=0 → 抛出 IllegalArgumentException")
        void zeroAmountThrows() {
            Member member = new Member();
            assertThatThrownBy(() -> member.spendPoints(0))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("canSpend 判断是否可消费")
    class CanSpendTests {

        @Test
        @DisplayName("amount>0 且余额足够 → true")
        void canSpendWhenSufficient() {
            Member member = Member.builder().availablePoints(100).build();
            assertThat(member.canSpend(50)).isTrue();
        }

        @Test
        @DisplayName("余额不足 → false")
        void cannotSpendWhenInsufficient() {
            Member member = Member.builder().availablePoints(10).build();
            assertThat(member.canSpend(50)).isFalse();
        }

        @Test
        @DisplayName("amount=0 → false")
        void cannotSpendZero() {
            Member member = Member.builder().availablePoints(100).build();
            assertThat(member.canSpend(0)).isFalse();
        }

        @Test
        @DisplayName("amount<0 → false")
        void cannotSpendNegative() {
            Member member = Member.builder().availablePoints(100).build();
            assertThat(member.canSpend(-1)).isFalse();
        }
    }

    @Nested
    @DisplayName("upgradeLevel 等级提升")
    class UpgradeLevelTests {

        @Test
        @DisplayName("totalPoints >= threshold → BRONZE → SILVER")
        void upgradeBronzeToSilver() {
            Member member = Member.builder().level("BRONZE").totalPoints(500).build();
            member.upgradeLevel(500);

            assertThat(member.getLevel()).isEqualTo("SILVER");
        }

        @Test
        @DisplayName("totalPoints >= threshold → SILVER → GOLD")
        void upgradeSilverToGold() {
            Member member = Member.builder().level("SILVER").totalPoints(2000).build();
            member.upgradeLevel(2000);

            assertThat(member.getLevel()).isEqualTo("GOLD");
        }

        @Test
        @DisplayName("totalPoints >= threshold → GOLD → DIAMOND")
        void upgradeGoldToDiamond() {
            Member member = Member.builder().level("GOLD").totalPoints(5000).build();
            member.upgradeLevel(5000);

            assertThat(member.getLevel()).isEqualTo("DIAMOND");
        }

        @Test
        @DisplayName("DIAMOND 是最高等级，不继续提升")
        void diamondStaysDiamond() {
            Member member = Member.builder().level("DIAMOND").totalPoints(10000).build();
            member.upgradeLevel(100);

            assertThat(member.getLevel()).isEqualTo("DIAMOND");
        }

        @Test
        @DisplayName("totalPoints < threshold → 等级不变")
        void belowThresholdKeepsLevel() {
            Member member = Member.builder().level("BRONZE").totalPoints(100).build();
            member.upgradeLevel(500);

            assertThat(member.getLevel()).isEqualTo("BRONZE");
        }

        @Test
        @DisplayName("threshold <= 0 → 不执行提升")
        void zeroThresholdNoop() {
            Member member = Member.builder().level("BRONZE").totalPoints(9999).build();
            member.upgradeLevel(0);

            assertThat(member.getLevel()).isEqualTo("BRONZE");
        }
    }

    @Nested
    @DisplayName("hasActiveCard 会员卡是否有效")
    class HasActiveCardTests {

        @Test
        @DisplayName("有卡号且未过期 → true")
        void activeCard() {
            Member member = Member.builder()
                    .memberCardNo("MC-001")
                    .cardExpireAt(LocalDateTime.now().plusDays(30))
                    .build();

            assertThat(member.hasActiveCard()).isTrue();
        }

        @Test
        @DisplayName("无卡号 → false")
        void noCardNumber() {
            Member member = Member.builder()
                    .cardExpireAt(LocalDateTime.now().plusDays(30))
                    .build();

            assertThat(member.hasActiveCard()).isFalse();
        }

        @Test
        @DisplayName("空卡号 → false")
        void blankCardNumber() {
            Member member = Member.builder()
                    .memberCardNo("   ")
                    .cardExpireAt(LocalDateTime.now().plusDays(30))
                    .build();

            assertThat(member.hasActiveCard()).isFalse();
        }

        @Test
        @DisplayName("无过期时间 → false")
        void noExpiry() {
            Member member = Member.builder()
                    .memberCardNo("MC-001")
                    .build();

            assertThat(member.hasActiveCard()).isFalse();
        }

        @Test
        @DisplayName("已过期 → false")
        void expiredCard() {
            Member member = Member.builder()
                    .memberCardNo("MC-001")
                    .cardExpireAt(LocalDateTime.now().minusDays(1))
                    .build();

            assertThat(member.hasActiveCard()).isFalse();
        }
    }
}

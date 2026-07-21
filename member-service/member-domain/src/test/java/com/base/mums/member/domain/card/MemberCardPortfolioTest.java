package com.base.mums.member.domain.card;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("会员年卡权益组合")
class MemberCardPortfolioTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 7, 17, 12, 0);

    @Test
    @DisplayName("先开普通再开尊享：尊享优先，普通剩余天数暂停并在尊享到期后恢复")
    void premiumPausesStandardAndFallsBackAfterExpiry() {
        MemberCardPortfolio cards = new MemberCardPortfolio();
        cards.activate(CardType.STANDARD_ANNUAL, 365, START);

        LocalDateTime upgradeAt = START.plusDays(30);
        cards.activate(CardType.PREMIUM_ANNUAL, 365, upgradeAt);

        MemberCardEntitlement premium = cards.entitlement(CardType.PREMIUM_ANNUAL).orElseThrow();
        MemberCardEntitlement standard = cards.entitlement(CardType.STANDARD_ANNUAL).orElseThrow();

        assertThat(cards.activeAt(upgradeAt).orElseThrow().getCardType()).isEqualTo(CardType.PREMIUM_ANNUAL);
        assertThat(premium.remainingDaysAt(upgradeAt)).isEqualTo(365);
        assertThat(standard.remainingDaysAt(upgradeAt)).isEqualTo(335);
        assertThat(standard.getServiceStartAt()).isEqualTo(premium.getExpireAt());
        assertThat(cards.activeAt(premium.getExpireAt()).orElseThrow().getCardType()).isEqualTo(CardType.STANDARD_ANNUAL);
        assertThat(standard.remainingDaysAt(premium.getExpireAt())).isEqualTo(335);
    }

    @Test
    @DisplayName("尊享生效期间续普通卡：只追加普通卡天数")
    void standardRenewalDuringPremiumOnlyExtendsStandardBalance() {
        MemberCardPortfolio cards = new MemberCardPortfolio();
        cards.activate(CardType.PREMIUM_ANNUAL, 365, START);
        cards.activate(CardType.STANDARD_ANNUAL, 365, START.plusDays(10));
        cards.activate(CardType.STANDARD_ANNUAL, 365, START.plusDays(20));

        MemberCardEntitlement premium = cards.entitlement(CardType.PREMIUM_ANNUAL).orElseThrow();
        MemberCardEntitlement standard = cards.entitlement(CardType.STANDARD_ANNUAL).orElseThrow();

        assertThat(premium.remainingDaysAt(START.plusDays(20))).isEqualTo(345);
        assertThat(standard.remainingDaysAt(START.plusDays(20))).isEqualTo(730);
        assertThat(standard.getServiceStartAt()).isEqualTo(premium.getExpireAt());
    }

    @Test
    @DisplayName("终止尚未开始的年卡：立即变为到期且不产生负区间")
    void terminateQueuedCardImmediately() {
        MemberCardEntitlement card = MemberCardEntitlement.builder()
                .cardType(CardType.STANDARD_ANNUAL)
                .serviceStartAt(START.plusDays(30))
                .expireAt(START.plusDays(395))
                .build();

        card.terminateAt(START);

        assertThat(card.getServiceStartAt()).isBefore(START);
        assertThat(card.getExpireAt()).isEqualTo(START);
        assertThat(card.isUsableAt(START)).isFalse();
        assertThat(card.remainingDaysAt(START)).isZero();
    }
}

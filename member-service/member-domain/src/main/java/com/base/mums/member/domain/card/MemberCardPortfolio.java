package com.base.mums.member.domain.card;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MemberCardPortfolio {
    private final Map<CardType, MemberCardEntitlement> entitlements = new EnumMap<>(CardType.class);

    public MemberCardPortfolio() {
    }

    public MemberCardPortfolio(Collection<MemberCardEntitlement> existing) {
        if (existing != null) {
            existing.forEach(card -> entitlements.put(card.getCardType(), card));
        }
    }

    public MemberCardEntitlement activate(CardType type, int days, LocalDateTime now) {
        if (days <= 0) throw new IllegalArgumentException("Card days must be positive");
        return type == CardType.PREMIUM_ANNUAL
                ? activatePremium(days, now)
                : activateStandard(days, now);
    }

    public Optional<MemberCardEntitlement> activeAt(LocalDateTime at) {
        return all().stream().filter(card -> card.isUsableAt(at)).findFirst();
    }

    public Optional<MemberCardEntitlement> entitlement(CardType type) {
        return Optional.ofNullable(entitlements.get(type));
    }

    public List<MemberCardEntitlement> all() {
        List<MemberCardEntitlement> cards = new ArrayList<>(entitlements.values());
        cards.sort(Comparator.comparingInt((MemberCardEntitlement card) -> card.getCardType().priority()).reversed());
        return cards;
    }

    public String statusOf(MemberCardEntitlement card, LocalDateTime at) {
        Optional<MemberCardEntitlement> active = activeAt(at);
        if (active.isPresent() && active.get().getCardType() == card.getCardType()) return "ACTIVE";
        if (card.getExpireAt() == null || !card.getExpireAt().isAfter(at)) return "EXPIRED";
        if (card.getCardType() == CardType.STANDARD_ANNUAL
                && entitlement(CardType.PREMIUM_ANNUAL).filter(premium -> premium.isUsableAt(at)).isPresent()) {
            return "PAUSED";
        }
        return card.getServiceStartAt() != null && card.getServiceStartAt().isAfter(at) ? "QUEUED" : "EXPIRED";
    }

    private MemberCardEntitlement activatePremium(int days, LocalDateTime now) {
        MemberCardEntitlement standard = entitlements.get(CardType.STANDARD_ANNUAL);
        Duration standardRemaining = standard == null ? Duration.ZERO : standard.remainingDurationAt(now);

        MemberCardEntitlement premium = entitlements.computeIfAbsent(CardType.PREMIUM_ANNUAL,
                type -> MemberCardEntitlement.builder().cardType(type).build());
        if (premium.isUsableAt(now)) {
            premium.setExpireAt(premium.getExpireAt().plusDays(days));
        } else {
            premium.setServiceStartAt(now);
            premium.setExpireAt(now.plusDays(days));
        }

        if (standard != null && !standardRemaining.isZero() && !standardRemaining.isNegative()) {
            standard.setServiceStartAt(premium.getExpireAt());
            standard.setExpireAt(premium.getExpireAt().plus(standardRemaining));
        }
        return premium;
    }

    private MemberCardEntitlement activateStandard(int days, LocalDateTime now) {
        MemberCardEntitlement standard = entitlements.computeIfAbsent(CardType.STANDARD_ANNUAL,
                type -> MemberCardEntitlement.builder().cardType(type).build());
        Optional<MemberCardEntitlement> premium = entitlement(CardType.PREMIUM_ANNUAL)
                .filter(card -> card.isUsableAt(now));

        if (premium.isEmpty() && standard.isUsableAt(now)) {
            standard.setExpireAt(standard.getExpireAt().plusDays(days));
            return standard;
        }

        Duration remaining = standard.remainingDurationAt(now);
        LocalDateTime start = premium.map(MemberCardEntitlement::getExpireAt).orElse(now);
        standard.setServiceStartAt(start);
        standard.setExpireAt(start.plus(remaining).plusDays(days));
        return standard;
    }
}

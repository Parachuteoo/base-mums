package com.base.mums.member.domain.card;

import java.util.Arrays;

public enum CardType {
    STANDARD_ANNUAL(100),
    PREMIUM_ANNUAL(200);

    private final int priority;

    CardType(int priority) {
        this.priority = priority;
    }

    public int priority() {
        return priority;
    }

    public static CardType fromCode(String code) {
        return Arrays.stream(values())
                .filter(value -> value.name().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown card type: " + code));
    }
}

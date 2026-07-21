package com.base.mums.member.domain.card;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberCardEntitlement {
    private Long id;
    private Long memberId;
    private CardType cardType;
    private LocalDateTime serviceStartAt;
    private LocalDateTime expireAt;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public boolean isUsableAt(LocalDateTime at) {
        return serviceStartAt != null && !serviceStartAt.isAfter(at)
                && expireAt != null && expireAt.isAfter(at);
    }

    public Duration remainingDurationAt(LocalDateTime at) {
        if (expireAt == null) return Duration.ZERO;
        LocalDateTime anchor = serviceStartAt != null && serviceStartAt.isAfter(at) ? serviceStartAt : at;
        if (!expireAt.isAfter(anchor)) return Duration.ZERO;
        return Duration.between(anchor, expireAt);
    }

    public long remainingDaysAt(LocalDateTime at) {
        long seconds = remainingDurationAt(at).getSeconds();
        return seconds <= 0 ? 0 : (seconds + 86_399) / 86_400;
    }

    /** Terminates this entitlement immediately while keeping the historical row. */
    public void terminateAt(LocalDateTime at) {
        if (at == null) throw new IllegalArgumentException("Termination time is required");
        if (serviceStartAt == null || serviceStartAt.isAfter(at)) {
            serviceStartAt = at.minusSeconds(1);
        }
        expireAt = at;
    }
}

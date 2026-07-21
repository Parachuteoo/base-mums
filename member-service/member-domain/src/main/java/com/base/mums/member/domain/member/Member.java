package com.base.mums.member.domain.member;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Member {

    private Long id;
    private Long userId;
    private String level;
    private int totalPoints;
    private int availablePoints;
    private LocalDateTime joinTime;
    private String memberCardNo;
    private String cardType;
    private String cardStatus;
    private LocalDateTime cardStartAt;
    private LocalDateTime cardExpireAt;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** Add points. Both total and available increase. */
    public void earnPoints(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Points to earn must be positive");
        }
        this.totalPoints += amount;
        this.availablePoints += amount;
    }

    /** Deduct available points. Fails if insufficient. */
    public void spendPoints(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Points to spend must be positive");
        }
        if (this.availablePoints < amount) {
            throw new IllegalStateException("Insufficient available points");
        }
        this.availablePoints -= amount;
    }

    public void reversePoints(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Points to reverse must be positive");
        this.totalPoints = Math.max(0, this.totalPoints - amount);
        this.availablePoints = Math.max(0, this.availablePoints - amount);
    }

    /** Check whether enough available points exist for the given amount. */
    public boolean canSpend(int amount) {
        return amount > 0 && this.availablePoints >= amount;
    }

    /** Promote to a higher level if total-points threshold is reached. */
    public void upgradeLevel(int threshold) {
        if (threshold <= 0) {
            return;
        }
        if (this.totalPoints >= threshold) {
            this.level = nextLevel(this.level);
        }
    }

    /** Whether the membership card is currently valid. */
    public boolean hasActiveCard() {
        return memberCardNo != null
                && !memberCardNo.isBlank()
                && cardExpireAt != null
                && cardExpireAt.isAfter(LocalDateTime.now());
    }

    public void refreshCardStatus() {
        if (memberCardNo == null || memberCardNo.isBlank()) cardStatus = "NONE";
        else cardStatus = cardExpireAt != null && cardExpireAt.isAfter(LocalDateTime.now()) ? "ACTIVE" : "EXPIRED";
    }

    private String nextLevel(String current) {
        switch (current) {
            case "BRONZE":  return "SILVER";
            case "SILVER":  return "GOLD";
            case "GOLD":    return "DIAMOND";
            default:        return current;
        }
    }
}

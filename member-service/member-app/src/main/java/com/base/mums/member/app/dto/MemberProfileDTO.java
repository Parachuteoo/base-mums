package com.base.mums.member.app.dto;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MemberProfileDTO {
    private boolean joined; private Long memberId; private Long userId; private String level; private String levelName;
    private String username; private String nickname; private String avatar; private String email; private String phone;
    private Integer accountStatus;
    private int totalPoints; private int availablePoints; private LocalDateTime joinTime; private String nextLevel;
    private int nextLevelThreshold; private int pointsToNextLevel; private int levelProgress;
    private List<BenefitDTO> benefits; private CardDTO card; private List<CardDTO> cards;
    @Data @Builder @NoArgsConstructor @AllArgsConstructor public static class BenefitDTO { private String code; private String name; private String description; }
    @Data @Builder @NoArgsConstructor @AllArgsConstructor public static class CardDTO { private String cardNo; private String cardType; private String cardName; private String cardStatus; private LocalDateTime cardStartAt; private LocalDateTime cardExpireAt; private long daysRemaining; private int priority; private boolean current; private String statusNote; }
}

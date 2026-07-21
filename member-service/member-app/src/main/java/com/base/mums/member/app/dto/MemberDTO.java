package com.base.mums.member.app.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MemberDTO {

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
}

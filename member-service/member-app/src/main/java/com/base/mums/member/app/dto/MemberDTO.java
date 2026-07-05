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
    private String memberCardNo;
    private LocalDateTime cardExpireAt;
    private LocalDateTime createTime;
}

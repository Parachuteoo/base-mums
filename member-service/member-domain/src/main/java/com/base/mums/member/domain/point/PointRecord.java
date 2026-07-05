package com.base.mums.member.domain.point;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointRecord {

    private Long id;
    private Long userId;
    private Long memberId;
    private int points;
    private String type;
    private String refId;
    private String remark;
    private LocalDateTime createTime;
}

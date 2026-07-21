package com.base.mums.member.domain.maintenance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberMaintenanceRecord {
    private Long id;
    private Long memberId;
    private Long operatorId;
    private String actionType;
    private String reason;
    private String beforeSnapshot;
    private String afterSnapshot;
    private LocalDateTime createTime;
}

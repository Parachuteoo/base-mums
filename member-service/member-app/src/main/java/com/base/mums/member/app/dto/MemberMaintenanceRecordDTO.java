package com.base.mums.member.app.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MemberMaintenanceRecordDTO {
    private Long id;
    private Long operatorId;
    private String actionType;
    private String reason;
    private String beforeSnapshot;
    private String afterSnapshot;
    private LocalDateTime createTime;
}

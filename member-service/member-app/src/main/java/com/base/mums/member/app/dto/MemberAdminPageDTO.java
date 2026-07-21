package com.base.mums.member.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberAdminPageDTO {
    private long total;
    private int pageNum;
    private int pageSize;
    private long activeCardCount;
    private long availablePointsTotal;
    private long orphanAccountCount;
    private List<MemberProfileDTO> records;
}

package com.base.mums.member.app.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PointRecordDTO {

    private Long id;
    private int points;
    private String type;
    private String refId;
    private String remark;
    private LocalDateTime createTime;
}

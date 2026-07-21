package com.base.mums.data.domain.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportCache {

    private Long id;
    private String reportType;
    private String reportData;
    private LocalDateTime generatedAt;
    private LocalDateTime createTime;
}

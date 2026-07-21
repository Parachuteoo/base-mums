package com.base.mums.data.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("report_cache")
public class ReportCachePO extends BaseEntity {

    private String reportType;
    private String reportData;
    private LocalDateTime generatedAt;
}

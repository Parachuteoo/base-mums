package com.base.mums.data.domain.report;

import java.time.LocalDateTime;
import java.util.List;

public interface ReportCacheRepository {

    ReportCache save(ReportCache reportCache);

    List<ReportCache> findByType(String reportType);

    List<ReportCache> findByTypeAndDate(String reportType, LocalDateTime start, LocalDateTime end);
}

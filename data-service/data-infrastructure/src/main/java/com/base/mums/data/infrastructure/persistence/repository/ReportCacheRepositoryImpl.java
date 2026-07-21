package com.base.mums.data.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.data.domain.report.ReportCache;
import com.base.mums.data.domain.report.ReportCacheRepository;
import com.base.mums.data.infrastructure.persistence.converter.ReportCacheConverter;
import com.base.mums.data.infrastructure.persistence.mapper.ReportCacheMapper;
import com.base.mums.data.infrastructure.persistence.po.ReportCachePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReportCacheRepositoryImpl implements ReportCacheRepository {

    private final ReportCacheMapper reportCacheMapper;
    private final ReportCacheConverter reportCacheConverter;

    @Override
    public ReportCache save(ReportCache reportCache) {
        ReportCachePO po = reportCacheConverter.toPO(reportCache);
        if (po.getId() == null) {
            reportCacheMapper.insert(po);
            po = reportCacheMapper.selectById(po.getId());
        } else {
            reportCacheMapper.updateById(po);
        }
        ReportCache result = reportCacheConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) {
            result.setId(po.getId());
        }
        return result;
    }

    @Override
    public List<ReportCache> findByType(String reportType) {
        LambdaQueryWrapper<ReportCachePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReportCachePO::getReportType, reportType);
        wrapper.orderByDesc(ReportCachePO::getGeneratedAt);
        List<ReportCachePO> poList = reportCacheMapper.selectList(wrapper);
        return reportCacheConverter.toDomainList(poList);
    }

    @Override
    public List<ReportCache> findByTypeAndDate(String reportType, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<ReportCachePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReportCachePO::getReportType, reportType);
        wrapper.between(ReportCachePO::getGeneratedAt, start, end);
        wrapper.orderByDesc(ReportCachePO::getGeneratedAt);
        List<ReportCachePO> poList = reportCacheMapper.selectList(wrapper);
        return reportCacheConverter.toDomainList(poList);
    }
}

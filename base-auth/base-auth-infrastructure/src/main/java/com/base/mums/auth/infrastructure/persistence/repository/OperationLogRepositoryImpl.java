package com.base.mums.auth.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.mums.auth.domain.log.OperationLog;
import com.base.mums.auth.domain.log.OperationLogRepository;
import com.base.mums.auth.infrastructure.persistence.mapper.OperationLogMapper;
import com.base.mums.auth.infrastructure.persistence.po.OperationLogPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OperationLogRepositoryImpl implements OperationLogRepository {

    private final OperationLogMapper operationLogMapper;

    @Override
    public void save(OperationLog operationLog) {
        OperationLogPO po = new OperationLogPO();
        po.setId(operationLog.getId());
        po.setModule(operationLog.getModule());
        po.setOperationType(operationLog.getOperationType());
        po.setDescription(operationLog.getDescription());
        po.setRequestMethod(operationLog.getRequestMethod());
        po.setRequestUrl(operationLog.getRequestUrl());
        po.setRequestParams(operationLog.getRequestParams());
        po.setResponseResult(operationLog.getResponseResult());
        po.setOperatorId(operationLog.getOperatorId());
        po.setOperatorName(operationLog.getOperatorName());
        po.setIpAddress(operationLog.getIpAddress());
        po.setCostTime(operationLog.getCostTime());
        po.setStatus(operationLog.getStatus());
        po.setCreateTime(operationLog.getCreateTime());
        po.setDeleted(operationLog.getDeleted());
        operationLogMapper.insert(po);
    }

    @Override
    public List<OperationLog> findList(String module, String keyword, Long pageNum, Long pageSize) {
        LambdaQueryWrapper<OperationLogPO> wrapper = new LambdaQueryWrapper<>();
        if (module != null && !module.isEmpty()) {
            wrapper.eq(OperationLogPO::getModule, module);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(OperationLogPO::getDescription, keyword);
        }
        wrapper.orderByDesc(OperationLogPO::getCreateTime);
        Page<OperationLogPO> page = new Page<>(pageNum, pageSize);
        Page<OperationLogPO> result = operationLogMapper.selectPage(page, wrapper);
        return result.getRecords().stream()
                .map(po -> OperationLog.builder()
                        .id(po.getId())
                        .module(po.getModule())
                        .operationType(po.getOperationType())
                        .description(po.getDescription())
                        .requestMethod(po.getRequestMethod())
                        .requestUrl(po.getRequestUrl())
                        .requestParams(po.getRequestParams())
                        .responseResult(po.getResponseResult())
                        .operatorId(po.getOperatorId())
                        .operatorName(po.getOperatorName())
                        .ipAddress(po.getIpAddress())
                        .costTime(po.getCostTime())
                        .status(po.getStatus())
                        .createTime(po.getCreateTime())
                        .deleted(po.getDeleted())
                        .build())
                .toList();
    }

    @Override
    public long count(String module, String keyword) {
        LambdaQueryWrapper<OperationLogPO> wrapper = new LambdaQueryWrapper<>();
        if (module != null && !module.isEmpty()) {
            wrapper.eq(OperationLogPO::getModule, module);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(OperationLogPO::getDescription, keyword);
        }
        return operationLogMapper.selectCount(wrapper);
    }
}

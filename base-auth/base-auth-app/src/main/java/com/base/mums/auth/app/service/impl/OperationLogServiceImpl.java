package com.base.mums.auth.app.service.impl;

import com.base.mums.auth.app.dto.PageResult;
import com.base.mums.auth.app.service.OperationLogService;
import com.base.mums.auth.domain.log.OperationLog;
import com.base.mums.auth.domain.log.OperationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogRepository operationLogRepository;

    @Override
    @Async
    public void record(OperationLog log) {
        operationLogRepository.save(log);
    }

    @Override
    public PageResult<OperationLog> findPage(String module, String keyword, Integer pageNum, Integer pageSize) {
        int pn = pageNum != null ? pageNum : 1;
        int ps = pageSize != null ? pageSize : 10;

        long total = operationLogRepository.count(module, keyword);
        List<OperationLog> logs = operationLogRepository.findList(module, keyword, (long) pn, (long) ps);

        return PageResult.of(total, (long) pn, (long) ps, logs);
    }
}

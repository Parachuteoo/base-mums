package com.base.mums.auth.app.service;

import com.base.mums.auth.app.dto.PageResult;
import com.base.mums.auth.domain.log.OperationLog;

public interface OperationLogService {

    void record(OperationLog log);

    PageResult<OperationLog> findPage(String module, String keyword, Integer pageNum, Integer pageSize);
}

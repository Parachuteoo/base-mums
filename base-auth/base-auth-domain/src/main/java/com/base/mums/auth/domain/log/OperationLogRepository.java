package com.base.mums.auth.domain.log;

import java.util.List;

public interface OperationLogRepository {

    void save(OperationLog log);

    List<OperationLog> findList(String module, String keyword, Long pageNum, Long pageSize);

    long count(String module, String keyword);
}

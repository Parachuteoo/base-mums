package com.base.mums.auth.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_operation_log")
public class OperationLogPO extends BaseEntity {

    private String module;
    private String operationType;
    private String description;
    private String requestMethod;
    private String requestUrl;
    private String requestParams;
    private String responseResult;
    private Long operatorId;
    private String operatorName;
    private String ipAddress;
    private Long costTime;
    private Integer status;
}

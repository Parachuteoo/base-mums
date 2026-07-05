package com.base.mums.auth.domain.log;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperationLog {

    private Long id;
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
    private LocalDateTime createTime;
    private Integer deleted;
}

package com.base.mums.auth.domain.log;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OperationLog 领域实体")
class OperationLogTest {

    @Test
    @DisplayName("Builder 完整构建所有字段")
    void buildAllFields() {
        LocalDateTime now = LocalDateTime.now();
        OperationLog log = OperationLog.builder()
                .id(1L)
                .module("用户管理")
                .operationType("CREATE")
                .description("创建用户 admin")
                .requestMethod("POST")
                .requestUrl("/api/auth/users")
                .requestParams("{\"username\":\"admin\"}")
                .responseResult("{\"code\":200}")
                .operatorId(1L)
                .operatorName("admin")
                .ipAddress("127.0.0.1")
                .costTime(150L)
                .status(1)
                .createTime(now)
                .deleted(0)
                .build();

        assertThat(log.getId()).isEqualTo(1L);
        assertThat(log.getModule()).isEqualTo("用户管理");
        assertThat(log.getOperationType()).isEqualTo("CREATE");
        assertThat(log.getDescription()).isEqualTo("创建用户 admin");
        assertThat(log.getRequestMethod()).isEqualTo("POST");
        assertThat(log.getRequestUrl()).isEqualTo("/api/auth/users");
        assertThat(log.getRequestParams()).isEqualTo("{\"username\":\"admin\"}");
        assertThat(log.getResponseResult()).isEqualTo("{\"code\":200}");
        assertThat(log.getOperatorId()).isEqualTo(1L);
        assertThat(log.getOperatorName()).isEqualTo("admin");
        assertThat(log.getIpAddress()).isEqualTo("127.0.0.1");
        assertThat(log.getCostTime()).isEqualTo(150L);
        assertThat(log.getStatus()).isEqualTo(1);
        assertThat(log.getCreateTime()).isEqualTo(now);
        assertThat(log.getDeleted()).isEqualTo(0);
    }

    @Test
    @DisplayName("无参构造创建空对象")
    void noArgsConstructor() {
        OperationLog log = new OperationLog();
        assertThat(log.getId()).isNull();
        assertThat(log.getModule()).isNull();
    }
}

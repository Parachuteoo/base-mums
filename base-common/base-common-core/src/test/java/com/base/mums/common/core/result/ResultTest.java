package com.base.mums.common.core.result;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Result 统一响应体")
class ResultTest {

    @Nested
    @DisplayName("成功响应 ok()")
    class SuccessResponses {

        @Test
        @DisplayName("无数据时 code=200, data=null")
        void okWithoutData() {
            Result<Void> result = Result.ok();

            assertThat(result.getCode()).isEqualTo(200);
            assertThat(result.getMessage()).isEqualTo("操作成功");
            assertThat(result.getData()).isNull();
            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getTimestamp()).isPositive();
        }

        @Test
        @DisplayName("带数据时 data 不为空")
        void okWithData() {
            Result<String> result = Result.ok("hello");

            assertThat(result.getCode()).isEqualTo(200);
            assertThat(result.getData()).isEqualTo("hello");
            assertThat(result.isSuccess()).isTrue();
        }

        @Test
        @DisplayName("自定义消息带数据")
        void okWithCustomMessage() {
            Result<Integer> result = Result.ok("自定义成功", 42);

            assertThat(result.getCode()).isEqualTo(200);
            assertThat(result.getMessage()).isEqualTo("自定义成功");
            assertThat(result.getData()).isEqualTo(42);
            assertThat(result.isSuccess()).isTrue();
        }
    }

    @Nested
    @DisplayName("失败响应 fail()")
    class FailureResponses {

        @Test
        @DisplayName("无参时 code=500")
        void failWithoutArgs() {
            Result<Void> result = Result.fail();

            assertThat(result.getCode()).isEqualTo(500);
            assertThat(result.getMessage()).isEqualTo("服务器内部错误");
            assertThat(result.getData()).isNull();
            assertThat(result.isSuccess()).isFalse();
        }

        @Test
        @DisplayName("自定义消息")
        void failWithMessage() {
            Result<Void> result = Result.fail("数据库连接失败");

            assertThat(result.getCode()).isEqualTo(500);
            assertThat(result.getMessage()).isEqualTo("数据库连接失败");
            assertThat(result.isSuccess()).isFalse();
        }

        @Test
        @DisplayName("自定义 code 和消息")
        void failWithCodeAndMessage() {
            Result<Void> result = Result.fail(1001, "用户不存在");

            assertThat(result.getCode()).isEqualTo(1001);
            assertThat(result.getMessage()).isEqualTo("用户不存在");
            assertThat(result.isSuccess()).isFalse();
        }

        @Test
        @DisplayName("通过 ResultCode 枚举构建")
        void failWithResultCode() {
            Result<Void> result = Result.fail(ResultCode.TOKEN_EXPIRED);

            assertThat(result.getCode()).isEqualTo(1003);
            assertThat(result.getMessage()).isEqualTo("Token已过期");
            assertThat(result.isSuccess()).isFalse();
        }

        @Test
        @DisplayName("通过 ResultCode + 自定义消息构建（自定义消息覆盖 ResultCode 消息）")
        void failWithResultCodeAndMessage() {
            Result<Void> result = Result.fail(ResultCode.USER_NOT_FOUND, "该用户已被删除");

            assertThat(result.getCode()).isEqualTo(1001);
            assertThat(result.getMessage()).isEqualTo("该用户已被删除");
            assertThat(result.isSuccess()).isFalse();
        }
    }

    @Test
    @DisplayName("timestamp 为当前毫秒时间戳")
    void timestampIsSet() {
        long before = System.currentTimeMillis();
        Result<Void> result = Result.ok();
        long after = System.currentTimeMillis();

        assertThat(result.getTimestamp()).isBetween(before, after);
    }
}

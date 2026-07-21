package com.base.mums.common.core.exception;

import com.base.mums.common.core.result.ResultCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("异常体系")
class BaseExceptionTest {

    @Nested
    @DisplayName("BusinessException")
    class BusinessExceptionTests {

        @Test
        @DisplayName("通过 code + message 构造")
        void constructWithCodeAndMessage() {
            BusinessException ex = new BusinessException(1001, "用户不存在");

            assertThat(ex.getCode()).isEqualTo(1001);
            assertThat(ex.getMessage()).isEqualTo("用户不存在");
            assertThat(ex).isInstanceOf(BaseException.class);
        }

        @Test
        @DisplayName("通过 ResultCode 构造")
        void constructWithResultCode() {
            BusinessException ex = new BusinessException(ResultCode.TOKEN_EXPIRED);

            assertThat(ex.getCode()).isEqualTo(1003);
            assertThat(ex.getMessage()).isEqualTo("Token已过期");
        }

        @Test
        @DisplayName("通过 ResultCode + 自定义消息构造")
        void constructWithResultCodeAndMessage() {
            BusinessException ex = new BusinessException(ResultCode.USER_NOT_FOUND, "自定义消息");

            assertThat(ex.getCode()).isEqualTo(1001);
            assertThat(ex.getMessage()).isEqualTo("自定义消息");
        }

        @Test
        @DisplayName("仅通过消息构造，code 默认为 500")
        void constructWithMessageOnly() {
            BusinessException ex = new BusinessException("业务错误");

            assertThat(ex.getCode()).isEqualTo(500);
            assertThat(ex.getMessage()).isEqualTo("业务错误");
        }

        @Test
        @DisplayName("可被 catch 并断言属性")
        void canBeCaughtAndAsserted() {
            assertThatThrownBy(() -> {
                throw new BusinessException(ResultCode.BAD_REQUEST);
            })
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(400);
        }
    }

    @Nested
    @DisplayName("ValidationException")
    class ValidationExceptionTests {

        @Test
        @DisplayName("默认 code=400")
        void defaultCodeIs400() {
            ValidationException ex = new ValidationException("字段不能为空");

            assertThat(ex.getCode()).isEqualTo(400);
            assertThat(ex.getMessage()).isEqualTo("字段不能为空");
        }

        @Test
        @DisplayName("自定义 ResultCode + 消息")
        void withResultCodeAndMessage() {
            ValidationException ex = new ValidationException(ResultCode.BAD_REQUEST, "邮箱格式错误");

            assertThat(ex.getCode()).isEqualTo(400);
            assertThat(ex.getMessage()).isEqualTo("邮箱格式错误");
        }
    }

    @Nested
    @DisplayName("UnauthorizedException")
    class UnauthorizedExceptionTests {

        @Test
        @DisplayName("无参构造默认 code=401")
        void defaultCodeIs401() {
            UnauthorizedException ex = new UnauthorizedException();

            assertThat(ex.getCode()).isEqualTo(401);
            assertThat(ex.getMessage()).isEqualTo("未授权，请先登录");
        }

        @Test
        @DisplayName("通过 ResultCode 构造")
        void withResultCode() {
            UnauthorizedException ex = new UnauthorizedException(ResultCode.TOKEN_EXPIRED);

            assertThat(ex.getCode()).isEqualTo(1003);
            assertThat(ex.getMessage()).isEqualTo("Token已过期");
        }

        @Test
        @DisplayName("自定义消息")
        void withCustomMessage() {
            UnauthorizedException ex = new UnauthorizedException("请重新登录");

            assertThat(ex.getCode()).isEqualTo(401);
            assertThat(ex.getMessage()).isEqualTo("请重新登录");
        }
    }

    @Nested
    @DisplayName("ForbiddenException")
    class ForbiddenExceptionTests {

        @Test
        @DisplayName("无参构造默认 code=403")
        void defaultCodeIs403() {
            ForbiddenException ex = new ForbiddenException();

            assertThat(ex.getCode()).isEqualTo(403);
            assertThat(ex.getMessage()).isEqualTo("无权限访问");
        }

        @Test
        @DisplayName("自定义消息")
        void withCustomMessage() {
            ForbiddenException ex = new ForbiddenException("只有管理员可以执行此操作");

            assertThat(ex.getCode()).isEqualTo(403);
            assertThat(ex.getMessage()).isEqualTo("只有管理员可以执行此操作");
        }
    }
}

package com.base.mums.common.core.util;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Assert 断言工具")
class AssertTest {

    @Nested
    @DisplayName("notNull")
    class NotNullTests {

        @Test
        @DisplayName("非 null 不抛异常")
        void passWhenNotNull() {
            assertThatCode(() -> Assert.notNull("hello", "不能为空"))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("null 抛出 BusinessException，code=400")
        void failWhenNull() {
            assertThatThrownBy(() -> Assert.notNull(null, "用户名不能为空"))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(400);
        }

        @Test
        @DisplayName("null 异常携带自定义消息")
        void failMessageMatches() {
            assertThatThrownBy(() -> Assert.notNull(null, "用户名不能为空"))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("用户名不能为空");
        }

        @Test
        @DisplayName("通过 ResultCode 重载抛出对应 code")
        void failWithResultCode() {
            assertThatThrownBy(() -> Assert.notNull(null, ResultCode.USER_NOT_FOUND))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(1001);
        }
    }

    @Nested
    @DisplayName("notEmpty(String)")
    class NotEmptyStringTests {

        @Test
        @DisplayName("非空字符串不抛异常")
        void passWhenNotEmpty() {
            assertThatCode(() -> Assert.notEmpty("hello", "不能为空"))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("null 字符串抛异常")
        void failWhenNull() {
            assertThatThrownBy(() -> Assert.notEmpty((String) null, "名称不能为空"))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("名称不能为空");
        }

        @Test
        @DisplayName("空字符串抛异常")
        void failWhenEmpty() {
            assertThatThrownBy(() -> Assert.notEmpty("", "名称不能为空"))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("纯空白字符抛异常")
        void failWhenBlank() {
            assertThatThrownBy(() -> Assert.notEmpty("   ", "名称不能为空"))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("notEmpty(Collection)")
    class NotEmptyCollectionTests {

        @Test
        @DisplayName("非空集合不抛异常")
        void passWhenNotEmpty() {
            assertThatCode(() -> Assert.notEmpty(List.of("a"), "列表不能为空"))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("null 集合抛异常")
        void failWhenNull() {
            assertThatThrownBy(() -> Assert.notEmpty((List<?>) null, "列表不能为空"))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("空集合抛异常")
        void failWhenEmpty() {
            assertThatThrownBy(() -> Assert.notEmpty(Collections.emptyList(), "列表不能为空"))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("isTrue")
    class IsTrueTests {

        @Test
        @DisplayName("true 不抛异常")
        void passWhenTrue() {
            assertThatCode(() -> Assert.isTrue(1 > 0, "条件不满足"))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("false 抛出 BusinessException")
        void failWhenFalse() {
            assertThatThrownBy(() -> Assert.isTrue(false, "状态必须为启用"))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("状态必须为启用");
        }

        @Test
        @DisplayName("false + ResultCode 抛出对应 code 异常")
        void failWithResultCode() {
            assertThatThrownBy(() -> Assert.isTrue(false, ResultCode.ACCOUNT_DISABLED))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code")
                    .isEqualTo(1006);
        }
    }
}

package com.base.mums.common.core.constant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("StatusEnum 通用状态枚举")
class StatusEnumTest {

    @Test
    @DisplayName("ENABLED code=1, description=启用")
    void enabledValues() {
        assertThat(StatusEnum.ENABLED.getCode()).isEqualTo(1);
        assertThat(StatusEnum.ENABLED.getDescription()).isEqualTo("启用");
    }

    @Test
    @DisplayName("DISABLED code=0, description=禁用")
    void disabledValues() {
        assertThat(StatusEnum.DISABLED.getCode()).isEqualTo(0);
        assertThat(StatusEnum.DISABLED.getDescription()).isEqualTo("禁用");
    }

    @ParameterizedTest
    @DisplayName("isEnabled — status=1 返回 true")
    @ValueSource(ints = {1})
    void isEnabledTrue(int status) {
        assertThat(StatusEnum.isEnabled(status)).isTrue();
    }

    @ParameterizedTest
    @DisplayName("isEnabled — status=0 返回 false")
    @ValueSource(ints = {0})
    void isEnabledFalseWhenZero(int status) {
        assertThat(StatusEnum.isEnabled(status)).isFalse();
    }

    @Test
    @DisplayName("isEnabled — status=null 返回 false")
    void isEnabledNullReturnsFalse() {
        assertThat(StatusEnum.isEnabled(null)).isFalse();
    }
}

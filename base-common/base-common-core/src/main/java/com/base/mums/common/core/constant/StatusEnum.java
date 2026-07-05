package com.base.mums.common.core.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通用状态枚举
 */
@Getter
@AllArgsConstructor
public enum StatusEnum {

    ENABLED(1, "启用"),
    DISABLED(0, "禁用");

    private final int code;
    private final String description;

    public static boolean isEnabled(Integer status) {
        return status != null && status == ENABLED.getCode();
    }
}

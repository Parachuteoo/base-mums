package com.base.mums.common.core.util;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;

import java.util.Collection;

/**
 * 断言工具类，用于业务参数校验
 */
public final class Assert {

    private Assert() {
    }

    public static void notNull(Object obj, String message) {
        if (obj == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), message);
        }
    }

    public static void notNull(Object obj, ResultCode resultCode) {
        if (obj == null) {
            throw new BusinessException(resultCode);
        }
    }

    public static void notEmpty(String str, String message) {
        if (str == null || str.trim().isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), message);
        }
    }

    public static void notEmpty(Collection<?> collection, String message) {
        if (collection == null || collection.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), message);
        }
    }

    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), message);
        }
    }

    public static void isTrue(boolean condition, ResultCode resultCode) {
        if (!condition) {
            throw new BusinessException(resultCode);
        }
    }
}

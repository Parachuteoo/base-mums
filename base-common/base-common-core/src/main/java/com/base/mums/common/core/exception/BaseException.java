package com.base.mums.common.core.exception;

import com.base.mums.common.core.result.ResultCode;
import lombok.Getter;

/**
 * 基础异常类，所有业务异常的父类
 */
@Getter
public abstract class BaseException extends RuntimeException {

    private final int code;

    protected BaseException(int code, String message) {
        super(message);
        this.code = code;
    }

    protected BaseException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    protected BaseException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }
}

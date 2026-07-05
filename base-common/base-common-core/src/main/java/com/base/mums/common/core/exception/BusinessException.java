package com.base.mums.common.core.exception;

import com.base.mums.common.core.result.ResultCode;

/**
 * 通用业务异常
 */
public class BusinessException extends BaseException {

    public BusinessException(int code, String message) {
        super(code, message);
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode);
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(resultCode, message);
    }

    public BusinessException(String message) {
        super(ResultCode.INTERNAL_ERROR.getCode(), message);
    }
}

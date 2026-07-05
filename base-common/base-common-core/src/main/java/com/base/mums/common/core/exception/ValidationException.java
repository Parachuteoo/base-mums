package com.base.mums.common.core.exception;

import com.base.mums.common.core.result.ResultCode;

/**
 * 参数校验异常
 */
public class ValidationException extends BaseException {

    public ValidationException(String message) {
        super(ResultCode.BAD_REQUEST.getCode(), message);
    }

    public ValidationException(ResultCode resultCode, String message) {
        super(resultCode, message);
    }
}

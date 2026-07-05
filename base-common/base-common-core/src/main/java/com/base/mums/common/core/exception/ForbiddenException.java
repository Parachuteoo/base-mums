package com.base.mums.common.core.exception;

import com.base.mums.common.core.result.ResultCode;

/**
 * 授权异常（无权限访问）
 */
public class ForbiddenException extends BaseException {

    public ForbiddenException() {
        super(ResultCode.FORBIDDEN);
    }

    public ForbiddenException(String message) {
        super(ResultCode.FORBIDDEN.getCode(), message);
    }
}

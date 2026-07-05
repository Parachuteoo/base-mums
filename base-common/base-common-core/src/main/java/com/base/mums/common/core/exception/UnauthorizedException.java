package com.base.mums.common.core.exception;

import com.base.mums.common.core.result.ResultCode;

/**
 * 认证异常（未登录或Token无效）
 */
public class UnauthorizedException extends BaseException {

    public UnauthorizedException() {
        super(ResultCode.UNAUTHORIZED);
    }

    public UnauthorizedException(ResultCode resultCode) {
        super(resultCode);
    }

    public UnauthorizedException(String message) {
        super(ResultCode.UNAUTHORIZED.getCode(), message);
    }
}

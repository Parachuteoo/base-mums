package com.base.mums.common.core.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    // ==================== 通用响应码 ====================
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // ==================== 认证相关 1000~1099 ====================
    USER_NOT_FOUND(1001, "用户不存在"),
    BAD_CREDENTIALS(1002, "用户名或密码错误"),
    TOKEN_EXPIRED(1003, "Token已过期"),
    TOKEN_INVALID(1004, "Token无效"),
    TOKEN_BLACKLISTED(1005, "Token已被注销"),
    ACCOUNT_DISABLED(1006, "账号已被禁用"),
    ACCOUNT_LOCKED(1007, "账号已被锁定，请稍后再试"),
    DUPLICATE_USERNAME(1008, "用户名已存在"),
    LOGIN_RETRY_EXCEEDED(1009, "登录重试次数超限，账户已锁定"),

    // ==================== 角色相关 1100~1199 ====================
    ROLE_NOT_FOUND(1101, "角色不存在"),
    ROLE_CODE_DUPLICATE(1102, "角色编码已存在"),
    ROLE_HAS_USERS(1103, "该角色下存在用户，不可删除"),

    // ==================== 权限相关 1200~1299 ====================
    PERMISSION_NOT_FOUND(1201, "权限不存在"),
    PERMISSION_CODE_DUPLICATE(1202, "权限编码已存在"),
    PERMISSION_HAS_CHILDREN(1203, "该权限存在子权限，不可删除"),

    // ==================== 业务相关 2000+ ====================
    EXHIBITION_NOT_FOUND(2001, "展览不存在"),
    TIME_SLOT_NOT_FOUND(2002, "时段不存在"),
    INVENTORY_INSUFFICIENT(2003, "该时段库存不足"),
    RESERVATION_NOT_FOUND(2004, "预约记录不存在"),
    ORDER_NOT_FOUND(2005, "订单不存在"),
    PAYMENT_FAILED(2006, "支付失败"),
    QR_CODE_INVALID(2007, "二维码无效或已过期"),
    TICKET_ALREADY_USED(2008, "票据已核销"),
    MEMBER_NOT_FOUND(2009, "会员不存在");

    private final int code;
    private final String message;
}

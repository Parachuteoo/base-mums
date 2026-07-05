package com.base.mums.common.security.annotation;

import java.lang.annotation.*;

/**
 * 权限校验注解，标注在Controller方法上
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {

    /** 权限编码，如 "sys:user:add" */
    String value();
}

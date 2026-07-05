package com.base.mums.common.security.annotation;

import java.lang.annotation.*;

/**
 * 角色校验注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresRole {

    /** 角色编码，如 "ADMIN" */
    String value();
}

package com.base.mums.common.core.util;

import cn.hutool.core.util.IdUtil;

/**
 * 雪花ID生成器，基于Hutool的Snowflake实现
 */
public final class SnowflakeIdGenerator {

    private SnowflakeIdGenerator() {
    }

    /**
     * 生成雪花ID
     */
    public static long nextId() {
        return IdUtil.getSnowflakeNextId();
    }

    /**
     * 生成雪花ID字符串
     */
    public static String nextIdStr() {
        return IdUtil.getSnowflakeNextIdStr();
    }
}

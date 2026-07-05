package com.base.mums.common.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.mums.common.core.constant.GlobalConstants;

/**
 * 控制器基类，提供通用分页辅助方法
 */
public abstract class BaseController {

    /**
     * 构建 MyBatis Plus 分页对象
     */
    protected <T> Page<T> getPage(Integer pageNum, Integer pageSize) {
        int num = (pageNum == null || pageNum < 1) ? GlobalConstants.DEFAULT_PAGE_NUM : pageNum;
        int size = (pageSize == null || pageSize < 1) ? GlobalConstants.DEFAULT_PAGE_SIZE : pageSize;
        size = Math.min(size, GlobalConstants.MAX_PAGE_SIZE);
        return new Page<>(num, size);
    }
}

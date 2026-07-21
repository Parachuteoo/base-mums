package com.base.mums.ticketing.app.dto;

import lombok.Data;

@Data
public class RefundPageQuery {
    private String status;
    private String keyword;
    private int pageNum = 1;
    private int pageSize = 10;

    public int getPageNum() {
        return Math.max(1, pageNum);
    }

    public int getPageSize() {
        return Math.max(1, Math.min(pageSize, 100));
    }
}

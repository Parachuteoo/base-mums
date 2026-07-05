package com.base.mums.guide.app.dto;

import lombok.Data;

@Data
public class GuidePageQuery {

    private String keyword;
    private Integer status;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}

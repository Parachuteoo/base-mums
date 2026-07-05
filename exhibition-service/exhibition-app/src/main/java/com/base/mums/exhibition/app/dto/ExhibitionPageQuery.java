package com.base.mums.exhibition.app.dto;

import lombok.Data;

@Data
public class ExhibitionPageQuery {

    private String keyword;
    private Integer status;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}

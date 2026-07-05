package com.base.mums.auth.app.dto;

import lombok.Data;

@Data
public class UserPageQuery {

    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String keyword;
    private Integer status;
}

package com.base.mums.auth.app.dto;

import lombok.Data;

@Data
public class RolePageQuery {

    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String keyword;
}

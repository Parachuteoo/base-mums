package com.base.mums.auth.app.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PermissionUpdateCommand {

    @NotNull(message = "权限ID不能为空")
    private Long id;

    private String permissionName;
    private String path;
    private String component;
    private String icon;
    private Integer status;
    private Integer sortOrder;
}

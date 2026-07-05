package com.base.mums.auth.app.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RoleUpdateCommand {

    @NotNull(message = "角色ID不能为空")
    private Long id;

    private String roleName;
    private String description;
    private Integer status;
    private Integer sortOrder;
}

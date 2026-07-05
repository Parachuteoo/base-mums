package com.base.mums.auth.adapter.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class AssignRolesRequest {

    @NotEmpty
    private List<Long> roleIds;
}

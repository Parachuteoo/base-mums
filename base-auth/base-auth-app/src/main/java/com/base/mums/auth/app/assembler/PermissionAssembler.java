package com.base.mums.auth.app.assembler;

import com.base.mums.auth.app.dto.PermissionCreateCommand;
import com.base.mums.auth.app.dto.PermissionDTO;
import com.base.mums.auth.app.dto.PermissionUpdateCommand;
import com.base.mums.auth.domain.permission.Permission;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PermissionAssembler {

    Permission toDomain(PermissionCreateCommand cmd);

    Permission toDomain(PermissionUpdateCommand cmd);

    PermissionDTO toDTO(Permission permission);

    List<PermissionDTO> toDTOList(List<Permission> permissions);
}

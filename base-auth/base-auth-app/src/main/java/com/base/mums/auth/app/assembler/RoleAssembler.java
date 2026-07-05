package com.base.mums.auth.app.assembler;

import com.base.mums.auth.app.dto.RoleCreateCommand;
import com.base.mums.auth.app.dto.RoleDTO;
import com.base.mums.auth.app.dto.RoleUpdateCommand;
import com.base.mums.auth.domain.role.Role;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoleAssembler {

    Role toDomain(RoleCreateCommand cmd);

    Role toDomain(RoleUpdateCommand cmd);

    RoleDTO toDTO(Role role);

    List<RoleDTO> toDTOList(List<Role> roles);
}

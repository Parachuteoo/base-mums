package com.base.mums.auth.infrastructure.persistence.converter;

import com.base.mums.auth.domain.role.Role;
import com.base.mums.auth.infrastructure.persistence.po.RolePO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoleConverter {

    RoleConverter INSTANCE = Mappers.getMapper(RoleConverter.class);

    Role toDomain(RolePO po);

    RolePO toPO(Role domain);

    List<Role> toDomainList(List<RolePO> poList);

    List<RolePO> toPOList(List<Role> domainList);
}

package com.base.mums.auth.infrastructure.persistence.converter;

import com.base.mums.auth.domain.permission.Permission;
import com.base.mums.auth.infrastructure.persistence.po.PermissionPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PermissionConverter {

    PermissionConverter INSTANCE = Mappers.getMapper(PermissionConverter.class);

    Permission toDomain(PermissionPO po);

    PermissionPO toPO(Permission domain);

    List<Permission> toDomainList(List<PermissionPO> poList);

    List<PermissionPO> toPOList(List<Permission> domainList);
}

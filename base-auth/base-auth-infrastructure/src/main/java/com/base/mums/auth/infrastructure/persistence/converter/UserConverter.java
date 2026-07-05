package com.base.mums.auth.infrastructure.persistence.converter;

import com.base.mums.auth.domain.user.User;
import com.base.mums.auth.infrastructure.persistence.po.UserPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserConverter {

    UserConverter INSTANCE = Mappers.getMapper(UserConverter.class);

    User toDomain(UserPO po);

    UserPO toPO(User domain);

    List<User> toDomainList(List<UserPO> poList);

    List<UserPO> toPOList(List<User> domainList);
}

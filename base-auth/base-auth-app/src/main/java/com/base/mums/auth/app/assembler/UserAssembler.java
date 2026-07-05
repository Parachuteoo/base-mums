package com.base.mums.auth.app.assembler;

import com.base.mums.auth.app.dto.UserCreateCommand;
import com.base.mums.auth.app.dto.UserDTO;
import com.base.mums.auth.app.dto.UserUpdateCommand;
import com.base.mums.auth.domain.user.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserAssembler {

    User toDomain(UserCreateCommand cmd);

    User toDomain(UserUpdateCommand cmd);

    UserDTO toDTO(User user);

    List<UserDTO> toDTOList(List<User> users);
}

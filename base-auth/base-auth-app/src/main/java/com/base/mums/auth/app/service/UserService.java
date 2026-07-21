package com.base.mums.auth.app.service;

import com.base.mums.auth.app.dto.PageResult;
import com.base.mums.auth.app.dto.RoleDTO;
import com.base.mums.auth.app.dto.UserCreateCommand;
import com.base.mums.auth.app.dto.UserDTO;
import com.base.mums.auth.app.dto.UserPageQuery;
import com.base.mums.auth.app.dto.UserUpdateCommand;

import java.util.List;

public interface UserService {

    PageResult<UserDTO> findPage(UserPageQuery q);

    UserDTO findById(Long id);

    List<UserDTO> findByIds(List<Long> ids);

    UserDTO create(UserCreateCommand cmd);

    UserDTO update(UserUpdateCommand cmd);

    void delete(Long id);

    void assignRoles(Long userId, List<Long> roleIds);

    List<RoleDTO> getUserRoles(Long userId);

    void resetPassword(Long userId, String newPassword);
}

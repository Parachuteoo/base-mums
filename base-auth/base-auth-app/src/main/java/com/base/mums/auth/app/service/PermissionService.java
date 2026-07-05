package com.base.mums.auth.app.service;

import com.base.mums.auth.app.dto.PermissionCreateCommand;
import com.base.mums.auth.app.dto.PermissionDTO;
import com.base.mums.auth.app.dto.PermissionUpdateCommand;

import java.util.List;

public interface PermissionService {

    List<PermissionDTO> findTree();

    List<PermissionDTO> findAll();

    PermissionDTO findById(Long id);

    PermissionDTO create(PermissionCreateCommand cmd);

    PermissionDTO update(PermissionUpdateCommand cmd);

    void delete(Long id);
}

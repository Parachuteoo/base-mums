package com.base.mums.auth.adapter.controller;

import com.base.mums.auth.app.dto.PermissionDTO;
import com.base.mums.auth.app.dto.RoleCreateCommand;
import com.base.mums.auth.app.dto.RoleDTO;
import com.base.mums.auth.app.dto.RolePageQuery;
import com.base.mums.auth.app.dto.RoleUpdateCommand;
import com.base.mums.auth.app.service.RoleService;
import com.base.mums.auth.adapter.dto.AssignPermissionsRequest;
import com.base.mums.auth.app.dto.PageResult;
import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresRole;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/roles")
@Slf4j
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @RequiresRole("SUPER_ADMIN")
    public Result<PageResult<RoleDTO>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        RolePageQuery query = new RolePageQuery();
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.setKeyword(keyword);
        return Result.ok(roleService.findPage(query));
    }

    @GetMapping("/all")
    @RequiresRole("SUPER_ADMIN")
    public Result<List<RoleDTO>> findAll() {
        return Result.ok(roleService.findAll());
    }

    @GetMapping("/{id}")
    @RequiresRole("SUPER_ADMIN")
    public Result<RoleDTO> findById(@PathVariable Long id) {
        return Result.ok(roleService.findById(id));
    }

    @PostMapping
    @RequiresRole("SUPER_ADMIN")
    public Result<RoleDTO> create(@RequestBody @Valid RoleCreateCommand command) {
        return Result.ok(roleService.create(command));
    }

    @PutMapping("/{id}")
    @RequiresRole("SUPER_ADMIN")
    public Result<RoleDTO> update(@PathVariable Long id, @RequestBody @Valid RoleUpdateCommand command) {
        command.setId(id);
        return Result.ok(roleService.update(command));
    }

    @DeleteMapping("/{id}")
    @RequiresRole("SUPER_ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.ok();
    }

    @GetMapping("/{id}/permissions")
    @RequiresRole("SUPER_ADMIN")
    public Result<List<PermissionDTO>> getRolePermissions(@PathVariable Long id) {
        return Result.ok(roleService.getRolePermissions(id));
    }

    @PutMapping("/{id}/permissions")
    @RequiresRole("SUPER_ADMIN")
    public Result<Void> assignPermissions(@PathVariable Long id, @RequestBody @Valid AssignPermissionsRequest request) {
        roleService.assignPermissions(id, request.getPermissionIds());
        return Result.ok();
    }
}

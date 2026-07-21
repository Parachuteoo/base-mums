package com.base.mums.auth.adapter.controller;

import com.base.mums.auth.app.dto.UserDTO;
import com.base.mums.auth.app.dto.UserPageQuery;
import com.base.mums.auth.app.dto.UserCreateCommand;
import com.base.mums.auth.app.dto.UserUpdateCommand;
import com.base.mums.auth.app.dto.RoleDTO;
import com.base.mums.auth.app.service.UserService;
import com.base.mums.auth.adapter.dto.AssignRolesRequest;
import com.base.mums.auth.adapter.dto.UserPasswordResetRequest;
import com.base.mums.auth.app.dto.PageResult;
import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresPermission;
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
@RequestMapping("/api/admin/users")
@Slf4j
public class UserController {

    private final UserService userService;

    @GetMapping
    @RequiresPermission("user:list")
    public Result<PageResult<UserDTO>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        UserPageQuery query = new UserPageQuery();
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.setKeyword(keyword);
        query.setStatus(status);
        return Result.ok(userService.findPage(query));
    }

    @GetMapping("/identities")
    @RequiresPermission("user:list")
    public Result<List<UserDTO>> findIdentities(@RequestParam List<Long> ids) {
        return Result.ok(userService.findByIds(ids));
    }

    @GetMapping("/{id}")
    @RequiresPermission("user:list")
    public Result<UserDTO> findById(@PathVariable Long id) {
        return Result.ok(userService.findById(id));
    }

    @PostMapping
    @RequiresPermission("user:add")
    public Result<UserDTO> create(@RequestBody @Valid UserCreateCommand command) {
        return Result.ok(userService.create(command));
    }

    @PutMapping("/{id}")
    @RequiresPermission("user:edit")
    public Result<UserDTO> update(@PathVariable Long id, @RequestBody @Valid UserUpdateCommand command) {
        command.setId(id);
        return Result.ok(userService.update(command));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("user:delete")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.ok();
    }

    @GetMapping("/{id}/roles")
    @RequiresRole("SUPER_ADMIN")
    public Result<List<RoleDTO>> getUserRoles(@PathVariable Long id) {
        return Result.ok(userService.getUserRoles(id));
    }

    @PutMapping("/{id}/roles")
    @RequiresRole("SUPER_ADMIN")
    public Result<Void> assignRoles(@PathVariable Long id, @RequestBody @Valid AssignRolesRequest request) {
        userService.assignRoles(id, request.getRoleIds());
        return Result.ok();
    }

    @PutMapping("/{id}/password")
    @RequiresPermission("user:edit")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody @Valid UserPasswordResetRequest request) {
        userService.resetPassword(id, request.getNewPassword());
        return Result.ok();
    }
}

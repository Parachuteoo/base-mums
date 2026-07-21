package com.base.mums.auth.adapter.controller;

import com.base.mums.auth.app.dto.PermissionCreateCommand;
import com.base.mums.auth.app.dto.PermissionDTO;
import com.base.mums.auth.app.dto.PermissionUpdateCommand;
import com.base.mums.auth.app.service.PermissionService;
import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresRole;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/permissions")
@Slf4j
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping
    @RequiresRole("SUPER_ADMIN")
    public Result<List<PermissionDTO>> listAll() {
        return Result.ok(permissionService.findAll());
    }

    @GetMapping("/tree")
    @RequiresRole("SUPER_ADMIN")
    public Result<List<PermissionDTO>> findTree() {
        return Result.ok(permissionService.findTree());
    }

    @GetMapping("/all")
    @RequiresRole("SUPER_ADMIN")
    public Result<List<PermissionDTO>> findAll() {
        return Result.ok(permissionService.findAll());
    }

    @GetMapping("/{id}")
    @RequiresRole("SUPER_ADMIN")
    public Result<PermissionDTO> findById(@PathVariable Long id) {
        return Result.ok(permissionService.findById(id));
    }

    @PostMapping
    @RequiresRole("SUPER_ADMIN")
    public Result<PermissionDTO> create(@RequestBody @Valid PermissionCreateCommand command) {
        return Result.ok(permissionService.create(command));
    }

    @PutMapping("/{id}")
    @RequiresRole("SUPER_ADMIN")
    public Result<PermissionDTO> update(@PathVariable Long id, @RequestBody @Valid PermissionUpdateCommand command) {
        command.setId(id);
        return Result.ok(permissionService.update(command));
    }

    @DeleteMapping("/{id}")
    @RequiresRole("SUPER_ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        permissionService.delete(id);
        return Result.ok();
    }
}

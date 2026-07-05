package com.base.mums.auth.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.auth.domain.permission.Permission;
import com.base.mums.auth.domain.permission.PermissionRepository;
import com.base.mums.auth.infrastructure.persistence.converter.PermissionConverter;
import com.base.mums.auth.infrastructure.persistence.mapper.PermissionMapper;
import com.base.mums.auth.infrastructure.persistence.po.PermissionPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PermissionRepositoryImpl implements PermissionRepository {

    private final PermissionMapper permissionMapper;
    private final PermissionConverter permissionConverter;

    @Override
    public Permission save(Permission permission) {
        PermissionPO po = permissionConverter.toPO(permission);
        if (po.getId() == null) {
            permissionMapper.insert(po);
            po = permissionMapper.selectById(po.getId());
        } else {
            permissionMapper.updateById(po);
        }
        return permissionConverter.toDomain(po);
    }

    @Override
    public Optional<Permission> findById(Long id) {
        PermissionPO po = permissionMapper.selectById(id);
        return Optional.ofNullable(permissionConverter.toDomain(po));
    }

    @Override
    public List<Permission> findAll() {
        LambdaQueryWrapper<PermissionPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(PermissionPO::getSortOrder);
        List<PermissionPO> poList = permissionMapper.selectList(wrapper);
        return permissionConverter.toDomainList(poList);
    }

    @Override
    public List<Permission> findByRoleId(Long roleId) {
        List<PermissionPO> poList = permissionMapper.selectByRoleId(roleId);
        return permissionConverter.toDomainList(poList);
    }

    @Override
    public List<Permission> findByUserId(Long userId) {
        List<PermissionPO> poList = permissionMapper.selectByUserId(userId);
        return permissionConverter.toDomainList(poList);
    }

    @Override
    public int updateById(Permission permission) {
        PermissionPO po = permissionConverter.toPO(permission);
        return permissionMapper.updateById(po);
    }

    @Override
    public int deleteById(Long id) {
        return permissionMapper.deleteById(id);
    }

    @Override
    public Optional<Permission> findByCode(String permissionCode) {
        LambdaQueryWrapper<PermissionPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PermissionPO::getPermissionCode, permissionCode);
        PermissionPO po = permissionMapper.selectOne(wrapper);
        return Optional.ofNullable(permissionConverter.toDomain(po));
    }

    @Override
    public boolean existsByPermissionCode(String permissionCode) {
        LambdaQueryWrapper<PermissionPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PermissionPO::getPermissionCode, permissionCode);
        return permissionMapper.selectCount(wrapper) > 0;
    }
}

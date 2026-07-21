package com.base.mums.auth.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.mums.auth.domain.role.Role;
import com.base.mums.auth.domain.role.RoleRepository;
import com.base.mums.auth.infrastructure.persistence.converter.RoleConverter;
import com.base.mums.auth.infrastructure.persistence.mapper.RoleMapper;
import com.base.mums.auth.infrastructure.persistence.mapper.RolePermissionMapper;
import com.base.mums.auth.infrastructure.persistence.po.RolePO;
import com.base.mums.auth.infrastructure.persistence.po.RolePermissionPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RoleRepositoryImpl implements RoleRepository {

    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final RoleConverter roleConverter;

    @Override
    public Role save(Role role) {
        RolePO po = roleConverter.toPO(role);
        if (po.getId() == null) {
            roleMapper.insert(po);
            po = roleMapper.selectById(po.getId());
        } else {
            roleMapper.updateById(po);
        }
        Role result = roleConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) result.setId(po.getId());
        return result;
    }

    @Override
    public Optional<Role> findById(Long id) {
        RolePO po = roleMapper.selectById(id);
        return Optional.ofNullable(roleConverter.toDomain(po));
    }

    @Override
    public Optional<Role> findByRoleCode(String roleCode) {
        LambdaQueryWrapper<RolePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePO::getRoleCode, roleCode);
        RolePO po = roleMapper.selectOne(wrapper);
        return Optional.ofNullable(roleConverter.toDomain(po));
    }

    @Override
    public List<Role> findAll() {
        LambdaQueryWrapper<RolePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(RolePO::getSortOrder);
        List<RolePO> poList = roleMapper.selectList(wrapper);
        return roleConverter.toDomainList(poList);
    }

    @Override
    public List<Role> findList(String keyword, Long pageNum, Long pageSize) {
        LambdaQueryWrapper<RolePO> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(RolePO::getRoleCode, keyword)
                    .or().like(RolePO::getRoleName, keyword));
        }
        Page<RolePO> page = new Page<>(pageNum, pageSize);
        Page<RolePO> result = roleMapper.selectPage(page, wrapper);
        return roleConverter.toDomainList(result.getRecords());
    }

    @Override
    public long count(String keyword) {
        LambdaQueryWrapper<RolePO> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(RolePO::getRoleCode, keyword)
                    .or().like(RolePO::getRoleName, keyword));
        }
        return roleMapper.selectCount(wrapper);
    }

    @Override
    public int updateById(Role role) {
        RolePO po = roleConverter.toPO(role);
        return roleMapper.updateById(po);
    }

    @Override
    public int deleteById(Long id) {
        return roleMapper.deleteById(id);
    }

    @Override
    public List<Role> findByUserId(Long userId) {
        List<RolePO> poList = roleMapper.selectByUserId(userId);
        return roleConverter.toDomainList(poList);
    }

    @Override
    public void removeRolePermissions(Long roleId) {
        rolePermissionMapper.deleteByRoleId(roleId);
    }

    @Override
    public void addRolePermission(Long roleId, Long permissionId) {
        RolePermissionPO rp = new RolePermissionPO();
        rp.setRoleId(roleId);
        rp.setPermissionId(permissionId);
        rolePermissionMapper.insert(rp);
    }
}

package com.base.mums.auth.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.mums.auth.domain.user.User;
import com.base.mums.auth.domain.user.UserRepository;
import com.base.mums.auth.infrastructure.persistence.converter.UserConverter;
import com.base.mums.auth.infrastructure.persistence.mapper.UserMapper;
import com.base.mums.auth.infrastructure.persistence.mapper.UserRoleMapper;
import com.base.mums.auth.infrastructure.persistence.po.UserPO;
import com.base.mums.auth.infrastructure.persistence.po.UserRolePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final UserConverter userConverter;

    @Override
    public User save(User user) {
        UserPO po = userConverter.toPO(user);
        if (po.getId() == null) {
            userMapper.insert(po);
            po = userMapper.selectById(po.getId());
        } else {
            userMapper.updateById(po);
        }
        User result = userConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) result.setId(po.getId());
        return result;
    }

    @Override
    public Optional<User> findById(Long id) {
        UserPO po = userMapper.selectById(id);
        return Optional.ofNullable(userConverter.toDomain(po));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPO::getUsername, username);
        UserPO po = userMapper.selectOne(wrapper);
        return Optional.ofNullable(userConverter.toDomain(po));
    }

    @Override
    public List<User> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(UserPO::getId, ids);
        return userConverter.toDomainList(userMapper.selectList(wrapper));
    }

    @Override
    public List<User> findList(String keyword, Integer status, Long pageNum, Long pageSize) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(UserPO::getUsername, keyword)
                    .or().like(UserPO::getNickname, keyword)
                    .or().like(UserPO::getPhone, keyword));
        }
        if (status != null) {
            wrapper.eq(UserPO::getStatus, status);
        }
        wrapper.orderByDesc(UserPO::getCreateTime);
        Page<UserPO> page = new Page<>(pageNum, pageSize);
        Page<UserPO> result = userMapper.selectPage(page, wrapper);
        return userConverter.toDomainList(result.getRecords());
    }

    @Override
    public long count(String keyword, Integer status) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(UserPO::getUsername, keyword)
                    .or().like(UserPO::getNickname, keyword)
                    .or().like(UserPO::getPhone, keyword));
        }
        if (status != null) {
            wrapper.eq(UserPO::getStatus, status);
        }
        return userMapper.selectCount(wrapper);
    }

    @Override
    public int updateById(User user) {
        UserPO po = userConverter.toPO(user);
        return userMapper.updateById(po);
    }

    @Override
    public int deleteById(Long id) {
        return userMapper.deleteById(id);
    }

    @Override
    public boolean existsByUsername(String username) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPO::getUsername, username);
        return userMapper.selectCount(wrapper) > 0;
    }

    @Override
    public List<User> findByRoleId(Long roleId) {
        List<UserPO> poList = userMapper.selectByRoleId(roleId);
        return userConverter.toDomainList(poList);
    }

    @Override
    public void removeUserRoles(Long userId) {
        userRoleMapper.deleteByUserId(userId);
    }

    @Override
    public void addUserRole(Long userId, Long roleId) {
        UserRolePO ur = new UserRolePO();
        ur.setUserId(userId);
        ur.setRoleId(roleId);
        userRoleMapper.insert(ur);
    }
}

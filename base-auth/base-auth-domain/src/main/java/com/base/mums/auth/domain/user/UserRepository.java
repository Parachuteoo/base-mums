package com.base.mums.auth.domain.user;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    List<User> findByIds(List<Long> ids);

    List<User> findList(String keyword, Integer status, Long pageNum, Long pageSize);

    long count(String keyword, Integer status);

    int updateById(User user);

    int deleteById(Long id);

    boolean existsByUsername(String username);

    List<User> findByRoleId(Long roleId);

    /** 移除用户的所有角色关联 */
    void removeUserRoles(Long userId);

    /** 添加用户-角色关联 */
    void addUserRole(Long userId, Long roleId);
}

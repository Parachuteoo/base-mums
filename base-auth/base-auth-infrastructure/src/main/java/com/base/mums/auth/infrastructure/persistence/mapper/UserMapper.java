package com.base.mums.auth.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.auth.infrastructure.persistence.po.UserPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<UserPO> {

    @Select("SELECT u.* FROM sys_user u INNER JOIN sys_user_role ur ON u.id = ur.user_id WHERE ur.role_id = #{roleId} AND u.deleted = 0")
    List<UserPO> selectByRoleId(Long roleId);
}

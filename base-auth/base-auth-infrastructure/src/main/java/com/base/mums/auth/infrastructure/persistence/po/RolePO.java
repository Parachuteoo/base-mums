package com.base.mums.auth.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class RolePO extends BaseEntity {

    private String roleCode;
    private String roleName;
    private String description;
    private Integer status;
    private Integer sortOrder;
}

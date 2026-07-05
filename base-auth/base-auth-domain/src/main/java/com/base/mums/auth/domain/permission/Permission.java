package com.base.mums.auth.domain.permission;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Permission {

    private Long id;
    private Long parentId;
    private String permissionCode;
    private String permissionName;
    private Integer permissionType;
    private String path;
    private String component;
    private String icon;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;

    /** 子权限（树形结构，非持久化字段） */
    private List<Permission> children;

    public boolean isMenu() {
        return permissionType != null && permissionType == 1;
    }

    public boolean isButton() {
        return permissionType != null && permissionType == 2;
    }
}

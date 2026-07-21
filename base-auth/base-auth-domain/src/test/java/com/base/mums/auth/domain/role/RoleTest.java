package com.base.mums.auth.domain.role;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Role 领域实体")
class RoleTest {

    @Test
    @DisplayName("Builder 完整构建所有字段")
    void buildAllFields() {
        LocalDateTime now = LocalDateTime.now();
        Role role = Role.builder()
                .id(1L)
                .roleCode("ADMIN")
                .roleName("管理员")
                .description("超级管理员角色")
                .status(1)
                .sortOrder(1)
                .createTime(now)
                .updateTime(now)
                .deleted(0)
                .build();

        assertThat(role.getId()).isEqualTo(1L);
        assertThat(role.getRoleCode()).isEqualTo("ADMIN");
        assertThat(role.getRoleName()).isEqualTo("管理员");
        assertThat(role.getDescription()).isEqualTo("超级管理员角色");
        assertThat(role.getStatus()).isEqualTo(1);
        assertThat(role.getSortOrder()).isEqualTo(1);
        assertThat(role.getCreateTime()).isEqualTo(now);
        assertThat(role.getUpdateTime()).isEqualTo(now);
        assertThat(role.getDeleted()).isEqualTo(0);
    }

    @Test
    @DisplayName("无参构造创建空对象")
    void noArgsConstructor() {
        Role role = new Role();
        assertThat(role.getId()).isNull();
        assertThat(role.getRoleCode()).isNull();
    }

    @Test
    @DisplayName("全参构造创建对象")
    void allArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        Role role = new Role(1L, "USER", "用户", "普通用户", 1, 2, now, now, 0);

        assertThat(role.getRoleCode()).isEqualTo("USER");
        assertThat(role.getRoleName()).isEqualTo("用户");
    }
}

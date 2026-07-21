package com.base.mums.auth.domain.permission;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Permission 领域实体")
class PermissionTest {

    @Nested
    @DisplayName("isMenu")
    class IsMenuTests {

        @Test
        @DisplayName("permissionType=1 → true")
        void menuWhenTypeIs1() {
            Permission p = Permission.builder().permissionType(1).build();
            assertThat(p.isMenu()).isTrue();
        }

        @Test
        @DisplayName("permissionType=2 → false")
        void notMenuWhenTypeIs2() {
            Permission p = Permission.builder().permissionType(2).build();
            assertThat(p.isMenu()).isFalse();
        }

        @Test
        @DisplayName("permissionType=null → false")
        void notMenuWhenTypeIsNull() {
            Permission p = Permission.builder().build();
            assertThat(p.isMenu()).isFalse();
        }
    }

    @Nested
    @DisplayName("isButton")
    class IsButtonTests {

        @Test
        @DisplayName("permissionType=2 → true")
        void buttonWhenTypeIs2() {
            Permission p = Permission.builder().permissionType(2).build();
            assertThat(p.isButton()).isTrue();
        }

        @Test
        @DisplayName("permissionType=1 → false")
        void notButtonWhenTypeIs1() {
            Permission p = Permission.builder().permissionType(1).build();
            assertThat(p.isButton()).isFalse();
        }

        @Test
        @DisplayName("permissionType=null → false")
        void notButtonWhenTypeIsNull() {
            Permission p = Permission.builder().build();
            assertThat(p.isButton()).isFalse();
        }
    }

    @Nested
    @DisplayName("树形结构")
    class TreeStructureTests {

        @Test
        @DisplayName("children 字段可设置和获取")
        void childrenField() {
            Permission parent = Permission.builder()
                    .id(1L).permissionName("系统管理")
                    .children(List.of(
                            Permission.builder().id(2L).permissionName("用户管理").build(),
                            Permission.builder().id(3L).permissionName("角色管理").build()
                    ))
                    .build();

            assertThat(parent.getChildren()).hasSize(2);
            assertThat(parent.getChildren()).extracting("permissionName")
                    .containsExactly("用户管理", "角色管理");
        }
    }

    @Test
    @DisplayName("Builder 完整构建所有字段")
    void buildAllFields() {
        LocalDateTime now = LocalDateTime.now();
        Permission p = Permission.builder()
                .id(1L)
                .parentId(0L)
                .permissionCode("sys:user:list")
                .permissionName("用户列表")
                .permissionType(1)
                .path("/sys/user")
                .component("sys/user/index")
                .icon("user")
                .sortOrder(1)
                .status(1)
                .createTime(now)
                .updateTime(now)
                .deleted(0)
                .build();

        assertThat(p.getPermissionCode()).isEqualTo("sys:user:list");
        assertThat(p.getPermissionType()).isEqualTo(1);
        assertThat(p.isMenu()).isTrue();
    }
}

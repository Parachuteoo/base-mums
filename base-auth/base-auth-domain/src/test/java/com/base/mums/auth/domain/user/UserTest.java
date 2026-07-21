package com.base.mums.auth.domain.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("User 领域实体")
class UserTest {

    @Nested
    @DisplayName("isActive")
    class IsActiveTests {

        @Test
        @DisplayName("status=1 → true")
        void activeWhenStatusIs1() {
            User user = User.builder().status(1).build();
            assertThat(user.isActive()).isTrue();
        }

        @Test
        @DisplayName("status=0 → false")
        void inactiveWhenStatusIs0() {
            User user = User.builder().status(0).build();
            assertThat(user.isActive()).isFalse();
        }

        @Test
        @DisplayName("status=null → false")
        void inactiveWhenStatusIsNull() {
            User user = User.builder().build();
            assertThat(user.isActive()).isFalse();
        }
    }

    @Nested
    @DisplayName("Builder")
    class BuilderTests {

        @Test
        @DisplayName("完整构建所有字段")
        void buildAllFields() {
            LocalDateTime now = LocalDateTime.now();
            User user = User.builder()
                    .id(1L)
                    .username("admin")
                    .password("encoded_pwd")
                    .nickname("管理员")
                    .email("admin@mums.com")
                    .phone("13800138000")
                    .avatar("/avatar.png")
                    .status(1)
                    .createTime(now)
                    .updateTime(now)
                    .deleted(0)
                    .build();

            assertThat(user.getId()).isEqualTo(1L);
            assertThat(user.getUsername()).isEqualTo("admin");
            assertThat(user.getPassword()).isEqualTo("encoded_pwd");
            assertThat(user.getNickname()).isEqualTo("管理员");
            assertThat(user.getEmail()).isEqualTo("admin@mums.com");
            assertThat(user.getPhone()).isEqualTo("13800138000");
            assertThat(user.getAvatar()).isEqualTo("/avatar.png");
            assertThat(user.getStatus()).isEqualTo(1);
            assertThat(user.getCreateTime()).isEqualTo(now);
            assertThat(user.getUpdateTime()).isEqualTo(now);
            assertThat(user.getDeleted()).isEqualTo(0);
        }

        @Test
        @DisplayName("无参构造创建空对象")
        void noArgsConstructor() {
            User user = new User();
            assertThat(user.getId()).isNull();
            assertThat(user.getUsername()).isNull();
            assertThat(user.isActive()).isFalse();
        }

        @Test
        @DisplayName("全参构造创建对象")
        void allArgsConstructor() {
            LocalDateTime now = LocalDateTime.now();
            User user = new User(1L, "admin", "pwd", "管理员", "a@b.com",
                    "138", "/a.png", 1, now, now, 0);

            assertThat(user.getId()).isEqualTo(1L);
            assertThat(user.getUsername()).isEqualTo("admin");
            assertThat(user.isActive()).isTrue();
        }
    }
}

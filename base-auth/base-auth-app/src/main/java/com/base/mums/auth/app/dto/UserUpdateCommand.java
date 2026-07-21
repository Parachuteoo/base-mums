package com.base.mums.auth.app.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserUpdateCommand {

    @NotNull(message = "用户ID不能为空")
    private Long id;

    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private Integer status;
}

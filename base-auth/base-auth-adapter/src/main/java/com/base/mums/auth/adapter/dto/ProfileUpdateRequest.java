package com.base.mums.auth.adapter.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileUpdateRequest {

    @Size(min = 1, max = 32, message = "昵称长度应为1到32个字符")
    @Pattern(regexp = ".*\\S.*", message = "昵称不能为空")
    private String nickname;

    @Size(max = 512, message = "头像地址不能超过512个字符")
    @Pattern(regexp = "^https?://.+$", message = "头像地址格式不正确")
    private String avatar;
}

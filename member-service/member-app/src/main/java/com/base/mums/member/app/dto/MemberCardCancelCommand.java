package com.base.mums.member.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MemberCardCancelCommand {
    /** ALL, STANDARD_ANNUAL or PREMIUM_ANNUAL. */
    @NotBlank(message = "取消范围不能为空")
    private String cardType;

    @NotBlank(message = "操作原因不能为空")
    @Size(min = 2, max = 200, message = "操作原因需为2至200个字")
    private String reason;
}

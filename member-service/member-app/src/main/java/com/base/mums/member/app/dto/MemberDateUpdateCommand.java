package com.base.mums.member.app.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class MemberDateUpdateCommand {
    @NotNull(message = "入会时间不能为空")
    private LocalDateTime joinTime;

    @Valid
    private List<CardDateItem> cards;

    @NotBlank(message = "操作原因不能为空")
    @Size(min = 2, max = 200, message = "操作原因需为2至200个字")
    private String reason;

    @Data
    public static class CardDateItem {
        @NotBlank(message = "年卡类型不能为空")
        private String cardType;
        @NotNull(message = "年卡开始时间不能为空")
        private LocalDateTime startAt;
        @NotNull(message = "年卡到期时间不能为空")
        private LocalDateTime expireAt;
    }
}

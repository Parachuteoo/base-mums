package com.base.mums.guide.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GuideCreateCommand {

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String avatar;

    private String languages;

    private String bio;
}

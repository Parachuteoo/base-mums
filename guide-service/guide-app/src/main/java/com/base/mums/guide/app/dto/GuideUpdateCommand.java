package com.base.mums.guide.app.dto;

import lombok.Data;

@Data
public class GuideUpdateCommand {

    private Long id;
    private String name;
    private String avatar;
    private String languages;
    private String bio;
    private Integer status;
}

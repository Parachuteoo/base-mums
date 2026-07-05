package com.base.mums.member.app.dto;

import lombok.Data;

@Data
public class SpendPointsCommand {

    private Long userId;
    private int points;
    /** EXCHANGE */
    private String type;
    private String refId;
    private String remark;
}

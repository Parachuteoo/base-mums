package com.base.mums.member.app.dto;

import lombok.Data;

@Data
public class EarnPointsCommand {

    private Long userId;
    private int points;
    /** PURCHASE / REFUND */
    private String type;
    private String refId;
    private String remark;
}

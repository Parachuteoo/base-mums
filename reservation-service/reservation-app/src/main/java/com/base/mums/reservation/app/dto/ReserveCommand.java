package com.base.mums.reservation.app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReserveCommand {

    @NotNull(message = "时段ID不能为空")
    private Long slotId;

    @NotNull(message = "预约数量不能为空")
    @Min(value = 1, message = "预约数量至少为1")
    private Integer quantity;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /** 票种：FREE, ADULT, CHILD, STUDENT, SENIOR */
    private String ticketType;
}

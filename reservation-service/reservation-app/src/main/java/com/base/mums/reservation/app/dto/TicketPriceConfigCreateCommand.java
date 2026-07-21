package com.base.mums.reservation.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TicketPriceConfigCreateCommand {

    @NotNull(message = "展览ID不能为空")
    private Long exhibitionId;

    @NotBlank(message = "票种不能为空")
    @Pattern(regexp = "(?i)FREE|ADULT|CHILD|STUDENT|SENIOR|GROUP",
            message = "票种只支持 FREE、ADULT、CHILD、STUDENT、SENIOR 或 GROUP")
    private String ticketType;

    @NotNull(message = "票价不能为空")
    @DecimalMin(value = "0.00", message = "票价不能小于0")
    @Digits(integer = 8, fraction = 2, message = "票价最多8位整数和2位小数")
    private BigDecimal price;

    @Size(max = 256, message = "票价说明不能超过256个字符")
    private String description;
}

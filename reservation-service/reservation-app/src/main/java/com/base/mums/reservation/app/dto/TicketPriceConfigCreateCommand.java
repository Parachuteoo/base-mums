package com.base.mums.reservation.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TicketPriceConfigCreateCommand {

    @NotNull(message = "展览ID不能为空")
    private Long exhibitionId;

    @NotBlank(message = "票种不能为空")
    private String ticketType;

    @NotNull(message = "票价不能为空")
    private BigDecimal price;

    private String description;
}

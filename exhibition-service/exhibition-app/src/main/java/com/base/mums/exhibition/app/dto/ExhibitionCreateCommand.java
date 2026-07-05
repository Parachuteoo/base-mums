package com.base.mums.exhibition.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ExhibitionCreateCommand {

    @NotBlank(message = "展览编码不能为空")
    private String exhibitionCode;

    @NotBlank(message = "展览名称不能为空")
    private String exhibitionName;

    private String description;

    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    private String posterUrl;
    private String organizer;
    private String venue;
}

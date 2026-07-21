package com.base.mums.exhibition.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ExhibitionCreateCommand {

    @NotBlank(message = "展览编码不能为空")
    @Size(max = 64, message = "展览编码不能超过64个字符")
    private String exhibitionCode;

    @NotBlank(message = "展览名称不能为空")
    @Size(max = 128, message = "展览名称不能超过128个字符")
    private String exhibitionName;

    @Size(max = 500, message = "展览简介不能超过500个字符")
    private String description;

    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    @Size(max = 512, message = "海报地址不能超过512个字符")
    private String posterUrl;

    @Size(max = 128, message = "主办方不能超过128个字符")
    private String organizer;

    @Size(max = 128, message = "展厅不能超过128个字符")
    private String venue;
}

package com.base.mums.exhibition.app.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ExhibitionUpdateCommand {

    private Long id;

    @Size(max = 128, message = "展览名称不能超过128个字符")
    @Pattern(regexp = ".*\\S.*", message = "展览名称不能为空")
    private String exhibitionName;

    @Size(max = 500, message = "展览简介不能超过500个字符")
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;

    @Size(max = 512, message = "海报地址不能超过512个字符")
    private String posterUrl;

    @Size(max = 128, message = "主办方不能超过128个字符")
    private String organizer;

    @Size(max = 128, message = "展厅不能超过128个字符")
    private String venue;
}

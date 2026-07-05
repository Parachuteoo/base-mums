package com.base.mums.exhibition.app.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ExhibitionUpdateCommand {

    @NotNull(message = "展览ID不能为空")
    private Long id;

    private String exhibitionName;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
    private String posterUrl;
    private String organizer;
    private String venue;
}

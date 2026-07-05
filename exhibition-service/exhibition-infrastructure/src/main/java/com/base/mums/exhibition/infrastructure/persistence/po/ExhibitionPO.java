package com.base.mums.exhibition.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exhibition")
public class ExhibitionPO extends BaseEntity {

    private String exhibitionCode;
    private String exhibitionName;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
    private String posterUrl;
    private String organizer;
    private String venue;
}

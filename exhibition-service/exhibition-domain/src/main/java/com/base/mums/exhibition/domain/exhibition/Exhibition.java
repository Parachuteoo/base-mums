package com.base.mums.exhibition.domain.exhibition;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Exhibition {

    private Long id;
    private String exhibitionCode;
    private String exhibitionName;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
    private String posterUrl;
    private String organizer;
    private String venue;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;

    /** 是否在可预约状态 */
    public boolean isPublishable() {
        return status != null && status == 1;
    }

    /** 是否已关闭 */
    public boolean isClosed() {
        return status != null && status == 2;
    }

    /** 草稿 */
    public boolean isDraft() {
        return status != null && status == 0;
    }
}

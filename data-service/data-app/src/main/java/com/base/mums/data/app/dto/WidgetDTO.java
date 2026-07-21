package com.base.mums.data.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WidgetDTO {

    private Long id;
    private String name;
    private String type;
    private String config;
    private Integer position;
}

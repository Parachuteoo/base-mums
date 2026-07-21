package com.base.mums.commonsvc.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResultDTO {

    private Long id;
    private String originalName;
    private String storagePath;
    private String url;
    private Long fileSize;
}

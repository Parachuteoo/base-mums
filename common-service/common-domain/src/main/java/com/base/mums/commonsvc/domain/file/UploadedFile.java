package com.base.mums.commonsvc.domain.file;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadedFile {

    private Long id;
    private String originalName;
    private String storagePath;
    private String url;
    private Long fileSize;
    private String mimeType;
    private Long uploaderId;
    private LocalDateTime createTime;
}

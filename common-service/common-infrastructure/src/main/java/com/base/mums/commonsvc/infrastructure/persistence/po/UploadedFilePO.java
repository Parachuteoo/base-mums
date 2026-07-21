package com.base.mums.commonsvc.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.mums.common.core.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("uploaded_file")
public class UploadedFilePO extends BaseEntity {

    private String originalName;
    private String storagePath;
    private Long fileSize;
    private String mimeType;
    private Long uploaderId;
}

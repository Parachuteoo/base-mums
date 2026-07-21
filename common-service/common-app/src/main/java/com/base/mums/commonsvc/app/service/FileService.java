package com.base.mums.commonsvc.app.service;

import com.base.mums.commonsvc.app.dto.FileUploadResultDTO;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    FileUploadResultDTO upload(MultipartFile file, Long uploaderId);

    FileUploadResultDTO getById(Long id);

    void delete(Long id);
}

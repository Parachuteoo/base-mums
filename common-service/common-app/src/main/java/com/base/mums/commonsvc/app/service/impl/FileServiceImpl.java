package com.base.mums.commonsvc.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.commonsvc.app.assembler.FileAssembler;
import com.base.mums.commonsvc.app.dto.FileUploadResultDTO;
import com.base.mums.commonsvc.app.service.FileService;
import com.base.mums.commonsvc.domain.file.FileStorageGateway;
import com.base.mums.commonsvc.domain.file.UploadedFile;
import com.base.mums.commonsvc.domain.file.UploadedFileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final UploadedFileRepository uploadedFileRepository;
    private final FileAssembler fileAssembler;
    private final FileStorageGateway fileStorageGateway;

    @Override
    public FileUploadResultDTO upload(MultipartFile file, Long uploaderId) {
        if (file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "File is empty");
        }

        String originalName = file.getOriginalFilename();
        String extension = safeExtension(originalName);
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String objectName = datePath + "/" + UUID.randomUUID() + extension;
        String storageKey;

        try (InputStream inputStream = file.getInputStream()) {
            storageKey = fileStorageGateway.upload(
                    objectName, inputStream, file.getSize(), file.getContentType());
        } catch (IOException | RuntimeException e) {
            log.error("Failed to upload file: {}", e.getMessage(), e);
            throw new BusinessException(ResultCode.INTERNAL_ERROR.getCode(), "文件上传失败");
        }

        UploadedFile uploadedFile = UploadedFile.builder()
                .originalName(originalName)
                .storagePath(storageKey)
                .fileSize(file.getSize())
                .mimeType(file.getContentType())
                .uploaderId(uploaderId)
                .createTime(LocalDateTime.now())
                .build();

        UploadedFile saved = uploadedFileRepository.save(uploadedFile);
        saved.setUrl(fileStorageGateway.getPublicUrl(saved.getStoragePath()));
        log.info("File uploaded: id={}, name={}, size={}", saved.getId(), originalName, file.getSize());
        return fileAssembler.toDTO(saved);
    }

    @Override
    public FileUploadResultDTO getById(Long id) {
        UploadedFile file = uploadedFileRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND.getCode(), "File not found"));
        file.setUrl(fileStorageGateway.getPublicUrl(file.getStoragePath()));
        return fileAssembler.toDTO(file);
    }

    @Override
    public void delete(Long id) {
        UploadedFile file = uploadedFileRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND.getCode(), "File not found"));

        try {
            fileStorageGateway.delete(file.getStoragePath());
        } catch (RuntimeException e) {
            log.error("Failed to delete stored file: {}", file.getStoragePath(), e);
            throw new BusinessException(ResultCode.INTERNAL_ERROR.getCode(), "文件删除失败");
        }

        uploadedFileRepository.deleteById(id);
        log.info("File deleted: id={}", id);
    }

    private String safeExtension(String originalName) {
        if (originalName == null || !originalName.contains(".")) {
            return "";
        }
        String extension = originalName.substring(originalName.lastIndexOf("."));
        return extension.matches("\\.[A-Za-z0-9]{1,10}")
                ? extension.toLowerCase(Locale.ROOT)
                : "";
    }
}

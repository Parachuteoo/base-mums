package com.base.mums.commonsvc.domain.file;

import java.util.List;
import java.util.Optional;

public interface UploadedFileRepository {

    UploadedFile save(UploadedFile file);

    Optional<UploadedFile> findById(Long id);

    List<UploadedFile> findByUploaderId(Long uploaderId);

    int deleteById(Long id);
}

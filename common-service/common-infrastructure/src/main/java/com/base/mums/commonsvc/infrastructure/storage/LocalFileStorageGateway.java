package com.base.mums.commonsvc.infrastructure.storage;

import com.base.mums.commonsvc.domain.file.FileStorageGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Component
@ConditionalOnProperty(prefix = "file.storage", name = "type", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageGateway implements FileStorageGateway {

    private final Path uploadRoot;

    public LocalFileStorageGateway(@Value("${file.upload.dir:./uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public String upload(String objectName, InputStream inputStream, long contentLength, String contentType) {
        Path target = safeResolve(objectName);
        try {
            Files.createDirectories(target.getParent());
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            return objectName;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save file locally", e);
        }
    }

    @Override
    public String getPublicUrl(String storageKey) {
        return safeResolve(storageKey).toString();
    }

    @Override
    public void delete(String storageKey) {
        try {
            Files.deleteIfExists(safeResolve(storageKey));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to delete local file", e);
        }
    }

    private Path safeResolve(String storageKey) {
        Path target = uploadRoot.resolve(storageKey).normalize();
        if (!target.startsWith(uploadRoot)) {
            throw new IllegalArgumentException("Invalid storage key");
        }
        return target;
    }
}

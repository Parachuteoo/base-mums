package com.base.mums.commonsvc.infrastructure.storage;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import com.base.mums.commonsvc.domain.file.FileStorageGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "file.storage", name = "type", havingValue = "oss")
public class AliyunOssFileStorageGateway implements FileStorageGateway {

    private final OSS ossClient;
    private final OssProperties properties;

    @Override
    public String upload(String objectName, InputStream inputStream, long contentLength, String contentType) {
        String objectKey = buildObjectKey(objectName);
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(contentLength);
        if (contentType != null && !contentType.isBlank()) {
            metadata.setContentType(contentType);
        }
        ossClient.putObject(properties.getBucketName(), objectKey, inputStream, metadata);
        return objectKey;
    }

    @Override
    public String getPublicUrl(String storageKey) {
        String baseUrl = properties.getPublicBaseUrl();
        if (baseUrl != null && !baseUrl.isBlank()) {
            return trimTrailingSlash(baseUrl) + "/" + storageKey;
        }

        String endpoint = trimTrailingSlash(properties.getEndpoint());
        int schemeEnd = endpoint.indexOf("://");
        String scheme = schemeEnd >= 0 ? endpoint.substring(0, schemeEnd + 3) : "https://";
        String host = schemeEnd >= 0 ? endpoint.substring(schemeEnd + 3) : endpoint;
        return scheme + properties.getBucketName() + "." + host + "/" + storageKey;
    }

    @Override
    public void delete(String storageKey) {
        ossClient.deleteObject(properties.getBucketName(), storageKey);
    }

    private String buildObjectKey(String objectName) {
        String prefix = properties.getObjectPrefix();
        if (prefix == null || prefix.isBlank()) {
            return objectName;
        }
        return trimSlashes(prefix) + "/" + objectName;
    }

    private static String trimTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private static String trimSlashes(String value) {
        return value.replaceAll("^/+|/+$", "");
    }
}

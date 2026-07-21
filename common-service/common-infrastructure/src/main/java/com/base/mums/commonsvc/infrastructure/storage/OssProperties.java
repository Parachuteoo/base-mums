package com.base.mums.commonsvc.infrastructure.storage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "aliyun.oss")
public class OssProperties {

    private String endpoint;
    private String region;
    private String bucketName;
    private String publicBaseUrl;
    private String objectPrefix = "mums";

    public void validate() {
        require(endpoint, "OSS_ENDPOINT");
        require(region, "OSS_REGION");
        require(bucketName, "OSS_BUCKET_NAME");
    }

    private static void require(String value, String environmentVariable) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required OSS configuration: " + environmentVariable);
        }
    }
}

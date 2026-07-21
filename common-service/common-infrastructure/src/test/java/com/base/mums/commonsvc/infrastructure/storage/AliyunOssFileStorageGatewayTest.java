package com.base.mums.commonsvc.infrastructure.storage;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AliyunOssFileStorageGatewayTest {

    private OSS ossClient;
    private AliyunOssFileStorageGateway gateway;

    @BeforeEach
    void setUp() {
        ossClient = mock(OSS.class);
        OssProperties properties = new OssProperties();
        properties.setEndpoint("https://oss-cn-hangzhou.aliyuncs.com");
        properties.setRegion("cn-hangzhou");
        properties.setBucketName("museum-assets");
        properties.setObjectPrefix("mums");
        gateway = new AliyunOssFileStorageGateway(ossClient, properties);
    }

    @Test
    void uploadsWithPrefixAndReturnsPublicUrl() {
        byte[] content = "museum".getBytes(StandardCharsets.UTF_8);

        String key = gateway.upload(
                "2026/07/16/poster.png",
                new ByteArrayInputStream(content),
                content.length,
                "image/png");

        assertEquals("mums/2026/07/16/poster.png", key);
        assertEquals(
                "https://museum-assets.oss-cn-hangzhou.aliyuncs.com/mums/2026/07/16/poster.png",
                gateway.getPublicUrl(key));
        verify(ossClient).putObject(
                eq("museum-assets"),
                eq(key),
                any(ByteArrayInputStream.class),
                any(ObjectMetadata.class));
    }

    @Test
    void deletesObjectFromConfiguredBucket() {
        gateway.delete("mums/2026/07/16/poster.png");

        verify(ossClient).deleteObject("museum-assets", "mums/2026/07/16/poster.png");
    }
}

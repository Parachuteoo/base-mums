package com.base.mums.commonsvc.domain.file;

import java.io.InputStream;

/**
 * 文件存储端口。应用层只依赖该接口，具体使用本地磁盘还是云存储由基础设施层决定。
 */
public interface FileStorageGateway {

    /**
     * 保存文件并返回持久化所需的存储键。
     */
    String upload(String objectName, InputStream inputStream, long contentLength, String contentType);

    /**
     * 根据存储键生成可供前端使用的访问地址。
     */
    String getPublicUrl(String storageKey);

    void delete(String storageKey);
}

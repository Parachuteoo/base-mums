package com.base.mums.common.security.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "mums.jwt")
public class JwtProperties {

    /** JWT密钥（HMAC-SHA256，至少256位，Base64编码） */
    private String secret = "YWJjZGVmZ2hpamtsbW5vcHFyc3R1dnd4eXoxMjM0NTY3ODkwYWJjZGVmZ2hpamtsbW5vcA==";

    /** 访问Token过期时间（秒），默认2小时 */
    private long accessTokenExpiration = 7200L;

    /** 刷新Token过期时间（秒），默认7天 */
    private long refreshTokenExpiration = 604800L;
}

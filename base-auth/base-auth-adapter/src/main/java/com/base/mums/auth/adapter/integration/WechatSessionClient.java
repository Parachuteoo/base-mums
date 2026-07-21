package com.base.mums.auth.adapter.integration;

import com.base.mums.auth.adapter.dto.WechatSessionResponse;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@Slf4j
public class WechatSessionClient {

    private final RestClient restClient = RestClient.create();

    @Value("${mums.wechat.mock-enabled:true}")
    private boolean mockEnabled;

    @Value("${mums.wechat.mock-open-id:local-dev-user}")
    private String mockOpenId;

    @Value("${mums.wechat.app-id:}")
    private String appId;

    @Value("${mums.wechat.app-secret:}")
    private String appSecret;

    public String exchangeCode(String code) {
        if (!StringUtils.hasText(code)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "微信登录凭证不能为空");
        }
        if (mockEnabled) {
            log.debug("Using the stable local WeChat identity");
            return mockOpenId;
        }
        if (!StringUtils.hasText(appId) || !StringUtils.hasText(appSecret)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "微信登录配置不完整");
        }

        try {
            WechatSessionResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("api.weixin.qq.com")
                            .path("/sns/jscode2session")
                            .queryParam("appid", appId)
                            .queryParam("secret", appSecret)
                            .queryParam("js_code", code)
                            .queryParam("grant_type", "authorization_code")
                            .build())
                    .retrieve()
                    .body(WechatSessionResponse.class);
            if (response == null || response.getErrorCode() != null || !StringUtils.hasText(response.getOpenId())) {
                String reason = response != null && StringUtils.hasText(response.getErrorMessage())
                        ? response.getErrorMessage()
                        : "无效的微信登录凭证";
                throw new BusinessException(ResultCode.UNAUTHORIZED, reason);
            }
            return response.getOpenId();
        } catch (BusinessException exception) {
            throw exception;
        } catch (RestClientException exception) {
            log.warn("Failed to exchange WeChat login code: {}", exception.getClass().getSimpleName());
            throw new BusinessException(ResultCode.UNAUTHORIZED, "微信登录服务暂不可用");
        }
    }
}

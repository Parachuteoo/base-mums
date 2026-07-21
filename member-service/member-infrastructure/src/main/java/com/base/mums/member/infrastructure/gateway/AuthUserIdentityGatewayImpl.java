package com.base.mums.member.infrastructure.gateway;

import com.base.mums.member.domain.gateway.UserIdentity;
import com.base.mums.member.domain.gateway.UserIdentityGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
public class AuthUserIdentityGatewayImpl implements UserIdentityGateway {
    private final RestTemplate restTemplate = new RestTemplate();
    private final String authServiceUrl;

    public AuthUserIdentityGatewayImpl(@Value("${auth.service.url:http://localhost:8081}") String authServiceUrl) {
        this.authServiceUrl = authServiceUrl;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<Long, UserIdentity> findByIds(Collection<Long> userIds) {
        List<Long> ids = userIds == null ? List.of() : userIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            return Map.of();
        }

        HttpHeaders headers = new HttpHeaders();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            String authorization = attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
            if (authorization != null && !authorization.isBlank()) {
                headers.set(HttpHeaders.AUTHORIZATION, authorization);
            }
        }

        String url = UriComponentsBuilder.fromHttpUrl(authServiceUrl + "/api/admin/users/identities")
                .queryParam("ids", ids.toArray())
                .build(true)
                .toUriString();
        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            Object data = response.getBody() == null ? null : response.getBody().get("data");
            if (!(data instanceof List<?> rows)) {
                return Map.of();
            }
            Map<Long, UserIdentity> result = new LinkedHashMap<>();
            for (Object row : rows) {
                if (!(row instanceof Map<?, ?> value) || !(value.get("id") instanceof Number id)) {
                    continue;
                }
                UserIdentity identity = UserIdentity.builder()
                        .userId(id.longValue())
                        .username(text(value.get("username")))
                        .nickname(text(value.get("nickname")))
                        .avatar(text(value.get("avatar")))
                        .email(text(value.get("email")))
                        .phone(text(value.get("phone")))
                        .status(value.get("status") instanceof Number status ? status.intValue() : null)
                        .build();
                result.put(identity.getUserId(), identity);
            }
            return result;
        } catch (RestClientException exception) {
            log.warn("Unable to enrich member identities from auth service: {}", exception.getMessage());
            return Map.of();
        }
    }

    private String text(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}

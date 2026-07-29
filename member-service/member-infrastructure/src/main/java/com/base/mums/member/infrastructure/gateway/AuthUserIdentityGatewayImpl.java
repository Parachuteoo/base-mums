package com.base.mums.member.infrastructure.gateway;

import com.base.mums.member.domain.gateway.UserIdentity;
import com.base.mums.member.domain.gateway.UserIdentityGateway;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
public class AuthUserIdentityGatewayImpl implements UserIdentityGateway {

    private final AuthUserFeignClient authUserClient;

    public AuthUserIdentityGatewayImpl(AuthUserFeignClient authUserClient) {
        this.authUserClient = authUserClient;
    }

    @Override
    public Map<Long, UserIdentity> findByIds(Collection<Long> userIds) {
        List<Long> ids = userIds == null
                ? List.of()
                : userIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            return Map.of();
        }

        try {
            AuthUserFeignClient.ApiResponse<List<AuthUserFeignClient.UserIdentityResponse>> response =
                    authUserClient.findIdentities(ids);
            if (response == null || response.code() == null || response.code() != 200
                    || response.data() == null) {
                log.warn("Unable to enrich member identities from auth service: {}",
                        response == null ? "empty response" : response.message());
                return Map.of();
            }

            Map<Long, UserIdentity> result = new LinkedHashMap<>();
            for (AuthUserFeignClient.UserIdentityResponse value : response.data()) {
                if (value == null || value.id() == null) {
                    continue;
                }
                UserIdentity identity = UserIdentity.builder()
                        .userId(value.id())
                        .username(value.username())
                        .nickname(value.nickname())
                        .avatar(value.avatar())
                        .email(value.email())
                        .phone(value.phone())
                        .status(value.status())
                        .build();
                result.put(identity.getUserId(), identity);
            }
            return result;
        } catch (FeignException | IllegalArgumentException exception) {
            log.warn("Unable to enrich member identities from auth service: {}", exception.getMessage());
            return Map.of();
        }
    }
}

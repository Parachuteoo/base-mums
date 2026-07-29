package com.base.mums.member.infrastructure.gateway;

import com.base.mums.member.domain.gateway.UserIdentity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthUserIdentityGatewayImplTest {

    @Mock
    private AuthUserFeignClient authUserClient;

    @Test
    void mapsTypedFeignResponseToDomainIdentity() {
        AuthUserIdentityGatewayImpl gateway = new AuthUserIdentityGatewayImpl(authUserClient);
        when(authUserClient.findIdentities(List.of(7L)))
                .thenReturn(new AuthUserFeignClient.ApiResponse<>(
                        200, "成功",
                        List.of(new AuthUserFeignClient.UserIdentityResponse(
                                7L, "visitor7", "观众七", null, null, "avatar.png",
                                1, LocalDateTime.now(), List.of("VISITOR"))),
                        System.currentTimeMillis()));

        Map<Long, UserIdentity> result = gateway.findByIds(Arrays.asList(7L, 7L, null));

        verify(authUserClient).findIdentities(List.of(7L));
        assertThat(result.get(7L).getNickname()).isEqualTo("观众七");
        assertThat(result.get(7L).getAvatar()).isEqualTo("avatar.png");
    }

    @Test
    void keepsExistingDegradationWhenAuthResponseFails() {
        AuthUserIdentityGatewayImpl gateway = new AuthUserIdentityGatewayImpl(authUserClient);
        when(authUserClient.findIdentities(List.of(7L)))
                .thenReturn(new AuthUserFeignClient.ApiResponse<>(
                        503, "认证服务不可用", null, System.currentTimeMillis()));

        assertThat(gateway.findByIds(List.of(7L))).isEmpty();
    }
}

package com.base.mums.member.infrastructure.gateway;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

/** 会员服务查询认证账号身份的声明式客户端。 */
@FeignClient(
        name = "base-auth",
        contextId = "memberAuthUserFeignClient",
        configuration = AuthFeignConfiguration.class)
public interface AuthUserFeignClient {

    @GetMapping("/api/admin/users/identities")
    ApiResponse<List<UserIdentityResponse>> findIdentities(@RequestParam("ids") List<Long> ids);

    record UserIdentityResponse(Long id,
                                String username,
                                String nickname,
                                String email,
                                String phone,
                                String avatar,
                                Integer status,
                                LocalDateTime createTime,
                                List<String> roleCodes) {
    }

    record ApiResponse<T>(Integer code, String message, T data, Long timestamp) {
    }
}

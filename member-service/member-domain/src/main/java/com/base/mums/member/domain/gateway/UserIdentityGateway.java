package com.base.mums.member.domain.gateway;

import java.util.Collection;
import java.util.Map;

public interface UserIdentityGateway {
    Map<Long, UserIdentity> findByIds(Collection<Long> userIds);
}

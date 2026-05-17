package com.amritanshu.auth.dto;

import com.amritanshu.auth.domain.ClientStatus;
import com.amritanshu.auth.domain.GrantType;
import java.util.Set;

public record ClientResponse(
        String id,
        String clientId,
        String clientSecret,
        String applicationName,
        ClientStatus status,
        Set<GrantType> allowedGrantTypes,
        Set<String> scopes
) {
}

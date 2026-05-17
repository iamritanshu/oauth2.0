package com.amritanshu.auth.domain;

import java.io.Serializable;
import java.time.Instant;
import java.util.Set;

public record StoredToken(
        String authenticationKey,
        String token,
        String refreshToken,
        String clientId,
        String userId,
        String username,
        Set<String> scopes,
        GrantType grantType,
        Instant issuedAt,
        Instant expiresAt
) implements Serializable {
}

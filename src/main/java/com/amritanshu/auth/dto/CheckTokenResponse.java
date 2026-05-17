package com.amritanshu.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.Set;

public record CheckTokenResponse(
        boolean active,

        @JsonProperty("client_id")
        String clientId,

        @JsonProperty("user_id")
        String userId,

        @JsonProperty("user_name")
        String username,

        Set<String> scope,

        @JsonProperty("expires_at")
        Instant expiresAt
) {
}

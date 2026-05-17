package com.amritanshu.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Set;

public record TokenResponse(
        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("token_type")
        String tokenType,

        @JsonProperty("refresh_token")
        String refreshToken,

        @JsonProperty("expires_in")
        long expiresIn,

        Set<String> scope,

        @JsonProperty("client_id")
        String clientId,

        @JsonProperty("user_name")
        String username
) {
}

package com.amritanshu.auth.dto;

import com.amritanshu.auth.domain.GrantType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

public record CreateClientRequest(
        @NotBlank
        String applicationName,

        @NotEmpty
        Set<GrantType> allowedGrantTypes,

        @NotEmpty
        Set<String> scopes,

        Long accessTokenTtlSeconds,
        Long refreshTokenTtlSeconds
) {
}

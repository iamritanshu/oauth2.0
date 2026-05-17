package com.amritanshu.auth.dto;

public record TokenRequest(
        String grantType,
        String clientId,
        String clientSecret,
        String username,
        String password,
        String refreshToken,
        String scope
) {
}

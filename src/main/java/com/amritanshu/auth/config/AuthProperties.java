package com.amritanshu.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "auth")
public record AuthProperties(
        String adminApiKey,
        long accessTokenTtlSeconds,
        long refreshTokenTtlSeconds,
        long clientCacheTtlSeconds,
        Login login
) {
    public record Login(int maxAttempts, long blockSeconds) {
    }
}

package com.amritanshu.auth.dto;

import java.time.Instant;

public record RedisHealthResponse(
        boolean connected,
        String response,
        long latencyMs,
        Instant checkedAt,
        String error
) {
}

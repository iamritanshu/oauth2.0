package com.amritanshu.auth.service;

import com.amritanshu.auth.dto.RedisHealthResponse;
import java.time.Instant;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Service;

@Service
public class RedisHealthService {

    private final RedisConnectionFactory connectionFactory;

    public RedisHealthService(RedisConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public RedisHealthResponse check() {
        long start = System.currentTimeMillis();

        try (RedisConnection connection = connectionFactory.getConnection()) {
            String pong = connection.ping();
            long duration = System.currentTimeMillis() - start;
            return new RedisHealthResponse(true, pong, duration, Instant.now(), null);
        } catch (Exception ex) {
            long duration = System.currentTimeMillis() - start;
            return new RedisHealthResponse(false, null, duration, Instant.now(), ex.getMessage());
        }
    }
}

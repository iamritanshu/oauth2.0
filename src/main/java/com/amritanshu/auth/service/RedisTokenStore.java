package com.amritanshu.auth.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.amritanshu.auth.domain.StoredToken;

import java.time.Duration;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisTokenStore implements TokenStore {

    private static final Logger log = LoggerFactory.getLogger(RedisTokenStore.class);

    private static final String ACCESS_PREFIX = "access_token:";
    private static final String AUTH_PREFIX = "auth_token:";
    private static final String REFRESH_PREFIX = "refresh_token:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisTokenStore(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void saveAccessToken(StoredToken token, Duration ttl) {
        save(accessKey(token.token()), token, ttl);
    }

    @Override
    public void saveAuthenticationToken(StoredToken token, Duration ttl) {
        save(authKey(token.authenticationKey()), token, ttl);
    }

    @Override
    public void saveRefreshToken(String refreshToken, StoredToken token, Duration ttl) {
        save(refreshKey(refreshToken), token, ttl);
    }

    @Override
    public Optional<StoredToken> findAccessToken(String token) {
        return read(accessKey(token));
    }

    @Override
    public Optional<StoredToken> findAuthenticationToken(String authenticationKey) {
        return read(authKey(authenticationKey));
    }

    @Override
    public Optional<StoredToken> findRefreshToken(String refreshToken) {
        return read(refreshKey(refreshToken));
    }

    @Override
    public void deleteAccessToken(String token) {
        delete(accessKey(token));
    }

    @Override
    public void deleteAuthenticationToken(String authenticationKey) {
        delete(authKey(authenticationKey));
    }

    @Override
    public void deleteRefreshToken(String refreshToken) {
        delete(refreshKey(refreshToken));
    }

    private void save(String key, StoredToken token, Duration ttl) {
        try {
            long start = System.nanoTime();

            String json = objectMapper.writeValueAsString(token);

            redisTemplate.opsForValue().set(key, json, ttl);

            logLatency("SAVE", key, start);

        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize token", ex);
        }
    }

    private Optional<StoredToken> read(String key) {

        long start = System.nanoTime();

        try {
            String value = redisTemplate.opsForValue().get(key);

            if (value == null) {
                return Optional.empty();
            }

            StoredToken token = objectMapper.readValue(value, StoredToken.class);

            return Optional.of(token);

        } catch (Exception ex) {

            log.warn("Corrupt Redis entry detected for key {}. Deleting.", key);

            delete(key);

            return Optional.empty();

        } finally {
            logLatency("READ", key, start);
        }
    }

    private void delete(String key) {

        long start = System.nanoTime();

        redisTemplate.delete(key);

        logLatency("DELETE", key, start);
    }

    private void logLatency(String operation, String key, long start) {

        long durationMs = (System.nanoTime() - start) / 1_000_000;

        if (durationMs > 20) {
            log.warn("Redis {} slow: {} ms for key={}", operation, durationMs, key);
        }
    }

    private String accessKey(String token) {
        return ACCESS_PREFIX + token;
    }

    private String authKey(String authenticationKey) {
        return AUTH_PREFIX + authenticationKey;
    }

    private String refreshKey(String token) {
        return REFRESH_PREFIX + token;
    }
}
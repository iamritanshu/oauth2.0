package com.amritanshu.auth.service;

import com.amritanshu.auth.config.AuthProperties;
import com.amritanshu.auth.domain.AppUser;
import com.amritanshu.auth.domain.AuthSession;
import com.amritanshu.auth.domain.GrantType;
import com.amritanshu.auth.domain.OAuthClient;
import com.amritanshu.auth.domain.StoredToken;
import com.amritanshu.auth.exception.InvalidGrantException;
import com.amritanshu.auth.exception.InvalidTokenException;
import com.amritanshu.auth.repository.AuthSessionRepository;
import com.amritanshu.auth.dto.CheckTokenResponse;
import com.amritanshu.auth.dto.TokenRequest;
import com.amritanshu.auth.dto.TokenResponse;

import java.time.Duration;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final ClientService clientService;
    private final UserService userService;
    private final TokenGenerator tokenGenerator;
    private final TokenStore tokenStore;
    private final AuthSessionRepository sessionRepository;
    private final AuthProperties authProperties;

    public AuthServiceImpl(ClientService clientService, UserService userService, TokenGenerator tokenGenerator, TokenStore tokenStore, AuthSessionRepository sessionRepository, AuthProperties authProperties) {
        this.clientService = clientService;
        this.userService = userService;
        this.tokenGenerator = tokenGenerator;
        this.tokenStore = tokenStore;
        this.sessionRepository = sessionRepository;
        this.authProperties = authProperties;
    }

    @Override
    public TokenResponse issueToken(TokenRequest request, String userAgent) {
        long start = System.currentTimeMillis();
        GrantType grantType = parseGrantType(request.grantType());
        try {
            return switch (grantType) {
                case CLIENT_CREDENTIALS -> issueClientToken(request, userAgent);
                case PASSWORD -> issuePasswordToken(request, userAgent);
                case REFRESH_TOKEN -> refresh(request, userAgent);
            };
        } finally {
            log.info("AuthService issueToken grantType={} clientId={} completed in {} ms",
                    grantType.value(), request.clientId(), System.currentTimeMillis() - start);
        }
    }

    @Override
    public TokenResponse refresh(TokenRequest request, String userAgent) {
        OAuthClient client = clientService.authenticate(request.clientId(), request.clientSecret(), GrantType.REFRESH_TOKEN);

        if (!StringUtils.hasText(request.refreshToken())) {
            throw new InvalidGrantException("Refresh token is required");
        }

        StoredToken oldToken = tokenStore.findRefreshToken(request.refreshToken()).orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

        if (!client.getClientId().equals(oldToken.clientId())) {
            throw new InvalidGrantException("Refresh token belongs to a different client");
        }

        StoredToken liveAccessToken = tokenStore.findAccessToken(oldToken.token()).orElse(null);
        if (isActive(liveAccessToken)) {
            return toTokenResponse(liveAccessToken);
        }

        tokenStore.deleteAccessToken(oldToken.token());
        if (StringUtils.hasText(oldToken.authenticationKey())) {
            tokenStore.deleteAuthenticationToken(oldToken.authenticationKey());
        }

        return persistAndStore(client, oldToken.userId(), oldToken.username(), oldToken.scopes(), GrantType.REFRESH_TOKEN, userAgent, oldToken.authenticationKey(), request.refreshToken());
    }

    @Override
    public CheckTokenResponse checkToken(String token) {
        StoredToken storedToken = tokenStore.findAccessToken(token).orElseThrow(() -> new InvalidTokenException("Invalid access token"));

        boolean active = storedToken.expiresAt().isAfter(Instant.now());
        return new CheckTokenResponse(active, storedToken.clientId(), storedToken.userId(), storedToken.username(), storedToken.scopes(), storedToken.expiresAt());
    }

    @Override
    public void logout(String token) {
        StoredToken storedToken = tokenStore.findAccessToken(token).orElseThrow(() -> new InvalidTokenException("Invalid access token"));

        tokenStore.deleteAccessToken(storedToken.token());
        if (StringUtils.hasText(storedToken.refreshToken())) {
            tokenStore.deleteRefreshToken(storedToken.refreshToken());
        }

        sessionRepository.findFirstByAccessTokenOrderByIssuedAtDesc(token).ifPresent(session -> {
            session.setRevoked(true);
            session.setRevokedAt(nowEpoch());
            sessionRepository.save(session);
        });
    }

    private TokenResponse issueClientToken(TokenRequest request, String userAgent) {
        long start = System.currentTimeMillis();
        OAuthClient client = clientService.authenticate(request.clientId(), request.clientSecret(), GrantType.CLIENT_CREDENTIALS);
        Set<String> scopes = resolveScopes(client, request.scope());
        String authenticationKey = authenticationKey(client.getClientId(), null, scopes, userAgent);
        TokenResponse cachedToken = findCachedToken(authenticationKey);
        if (cachedToken != null) {
            log.info("client_credentials token returned from Redis cache in {} ms", System.currentTimeMillis() - start);
            return cachedToken;
        }
        TokenResponse response = persistAndStore(client, null, null, scopes, GrantType.CLIENT_CREDENTIALS, userAgent, authenticationKey, null);
        log.info("client_credentials token generated and stored in {} ms", System.currentTimeMillis() - start);
        return response;
    }

    private TokenResponse issuePasswordToken(TokenRequest request, String userAgent) {
        long start = System.currentTimeMillis();
        OAuthClient client = clientService.authenticate(request.clientId(), request.clientSecret(), GrantType.PASSWORD);
        if (!StringUtils.hasText(request.username()) || !StringUtils.hasText(request.password())) {
            throw new InvalidGrantException("Username and password are required");
        }
        AppUser user = userService.authenticate(request.username(), request.password());
        Set<String> scopes = resolveScopes(client, request.scope());
        String authenticationKey = authenticationKey(client.getClientId(), user.getUsername(), scopes, userAgent);
        TokenResponse cachedToken = findCachedToken(authenticationKey);
        if (cachedToken != null) {
            log.info("password token returned from Redis cache in {} ms", System.currentTimeMillis() - start);
            return cachedToken;
        }
        TokenResponse response = persistAndStore(client, user.getId(), user.getUsername(), scopes, GrantType.PASSWORD, userAgent, authenticationKey, null);
        log.info("password token generated and stored in {} ms", System.currentTimeMillis() - start);
        return response;
    }

    private TokenResponse persistAndStore(OAuthClient client, String userId, String username, Set<String> scopes, GrantType grantType, String userAgent, String authenticationKey, String existingRefreshToken) {
        Instant issuedAt = Instant.now();
        long accessTtl = client.getAccessTokenTtlSeconds() != null ? client.getAccessTokenTtlSeconds() : authProperties.accessTokenTtlSeconds();
        long refreshTtl = client.getRefreshTokenTtlSeconds() != null ? client.getRefreshTokenTtlSeconds() : authProperties.refreshTokenTtlSeconds();
        String cacheKey = StringUtils.hasText(authenticationKey) ? authenticationKey : authenticationKey(client.getClientId(), username, scopes, userAgent);

        String accessToken = tokenGenerator.generate();
        String refreshToken = grantType == GrantType.CLIENT_CREDENTIALS ? null : StringUtils.hasText(existingRefreshToken) ? existingRefreshToken : tokenGenerator.generate();
        Instant accessExpiresAt = issuedAt.plusSeconds(accessTtl);
        Instant refreshExpiresAt = refreshToken == null ? null : issuedAt.plusSeconds(refreshTtl);

        StoredToken storedToken = new StoredToken(cacheKey, accessToken, refreshToken, client.getClientId(), userId, username, scopes, grantType, issuedAt, accessExpiresAt);

        tokenStore.saveAuthenticationToken(storedToken, Duration.ofSeconds(accessTtl));
        tokenStore.saveAccessToken(storedToken, Duration.ofSeconds(accessTtl));
        if (refreshToken != null) {
            tokenStore.saveRefreshToken(refreshToken, storedToken, Duration.ofSeconds(refreshTtl));
        }

        AuthSession session = new AuthSession();
        session.setAccessToken(accessToken);
        session.setRefreshToken(refreshToken);
        session.setClientId(client.getClientId());
        session.setUserId(userId);
        session.setUsername(username);
        session.setUserAgent(userAgent);
        session.setScopes(scopes);
        session.setGrantType(grantType);
        session.setIssuedAt(issuedAt.getEpochSecond());
        session.setAccessTokenExpiresAt(accessExpiresAt.getEpochSecond());
        session.setRefreshTokenExpiresAt(refreshExpiresAt == null ? null : refreshExpiresAt.getEpochSecond());
        sessionRepository.save(session);

        return toTokenResponse(storedToken);
    }

    private TokenResponse findCachedToken(String authenticationKey) {
        StoredToken token = tokenStore.findAuthenticationToken(authenticationKey).orElse(null);
        if (isActive(token)) {
            return toTokenResponse(token);
        }
        if (token != null) {
            tokenStore.deleteAuthenticationToken(authenticationKey);
            tokenStore.deleteAccessToken(token.token());
        }
        return null;
    }

    private boolean isActive(StoredToken token) {
        return token != null && token.expiresAt().isAfter(Instant.now());
    }

    private TokenResponse toTokenResponse(StoredToken token) {
        long secondsRemaining = Math.max(0, Duration.between(Instant.now(), token.expiresAt()).toSeconds());
        return new TokenResponse(token.token(), "bearer", token.refreshToken(), secondsRemaining, token.scopes(), token.clientId(), token.username());
    }

    private String authenticationKey(String clientId, String username, Set<String> scopes, String userAgent) {
        String keySource = clientId + "~~" + nullSafe(username) + "~~" + String.join(",", scopes.stream().sorted().toList()) + "~~" + nullSafe(userAgent);
        return clientId + ":" + sha256(keySource);
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private long nowEpoch() {
        return Instant.now().getEpochSecond();
    }

    private GrantType parseGrantType(String grantType) {
        if (!StringUtils.hasText(grantType)) {
            throw new InvalidGrantException("Grant type is required");
        }
        try {
            return GrantType.from(grantType);
        } catch (IllegalArgumentException ex) {
            throw new InvalidGrantException(ex.getMessage());
        }
    }

    private Set<String> resolveScopes(OAuthClient client, String requestedScope) {
        if (!StringUtils.hasText(requestedScope)) {
            return client.getScopes();
        }

        Set<String> requested = Set.of(requestedScope.split(" "));
        if (!client.getScopes().containsAll(requested)) {
            throw new InvalidGrantException("Requested scope is not allowed");
        }
        return new HashSet<>(requested);
    }
}

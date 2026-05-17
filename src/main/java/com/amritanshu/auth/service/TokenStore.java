package com.amritanshu.auth.service;

import com.amritanshu.auth.domain.StoredToken;
import java.time.Duration;
import java.util.Optional;

public interface TokenStore {

    void saveAccessToken(StoredToken token, Duration ttl);

    void saveAuthenticationToken(StoredToken token, Duration ttl);

    void saveRefreshToken(String refreshToken, StoredToken token, Duration ttl);

    Optional<StoredToken> findAccessToken(String token);

    Optional<StoredToken> findAuthenticationToken(String authenticationKey);

    Optional<StoredToken> findRefreshToken(String refreshToken);

    void deleteAccessToken(String token);

    void deleteAuthenticationToken(String authenticationKey);

    void deleteRefreshToken(String refreshToken);
}

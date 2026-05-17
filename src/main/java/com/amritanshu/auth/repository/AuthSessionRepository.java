package com.amritanshu.auth.repository;

import com.amritanshu.auth.domain.AuthSession;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuthSessionRepository extends MongoRepository<AuthSession, String> {

    Optional<AuthSession> findFirstByAccessTokenOrderByIssuedAtDesc(String accessToken);

    Optional<AuthSession> findFirstByRefreshTokenOrderByIssuedAtDesc(String refreshToken);
}

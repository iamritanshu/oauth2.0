package com.amritanshu.auth.repository;

import com.amritanshu.auth.domain.OAuthClient;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OAuthClientRepository extends MongoRepository<OAuthClient, String> {

    Optional<OAuthClient> findByClientId(String clientId);

    boolean existsByClientId(String clientId);
}

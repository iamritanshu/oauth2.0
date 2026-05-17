package com.amritanshu.auth.domain;

import java.util.HashSet;
import java.util.Set;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "ms_clients")
public class OAuthClient {

    @Id
    private String id;

    @Indexed(unique = true)
    private String clientId;

    private String clientSecretHash;
    private String applicationName;
    private ClientStatus status = ClientStatus.ACTIVE;
    private Set<GrantType> allowedGrantTypes = new HashSet<>();
    private Set<String> scopes = new HashSet<>();
    private Long accessTokenTtlSeconds;
    private Long refreshTokenTtlSeconds;
    private Long expiresAt;
    private Long suspendedUntil;
    private Long createdAt;
    private Long updatedAt;
}

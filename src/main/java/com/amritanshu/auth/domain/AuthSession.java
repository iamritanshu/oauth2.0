package com.amritanshu.auth.domain;

import java.util.Set;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "ru_authSessions")
public class AuthSession {

    @Id
    private String id;

    @Indexed
    private String accessToken;

    @Indexed
    private String refreshToken;

    private String clientId;
    private String userId;
    private String username;
    private String userAgent;
    private Set<String> scopes;
    private GrantType grantType;
    private Long issuedAt;
    private Long accessTokenExpiresAt;
    private Long refreshTokenExpiresAt;
    private boolean revoked;
    private Long revokedAt;
}

package com.amritanshu.auth.domain;

import java.util.HashSet;
import java.util.Set;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "ms_users")
public class AppUser {

    @Id
    private String id;

    @Indexed(unique = true)
    private String username;

    @Indexed(unique = true)
    private String email;

    private String passwordHash;
    private String displayName;
    private AccountStatus status = AccountStatus.ACTIVE;
    private Set<String> roles = new HashSet<>();
    private int failedLoginAttempts;
    private Long blockedUntil;
    private Long createdAt;
    private Long updatedAt;
}

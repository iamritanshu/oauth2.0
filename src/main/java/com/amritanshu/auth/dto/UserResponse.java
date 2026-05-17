package com.amritanshu.auth.dto;

import com.amritanshu.auth.domain.AccountStatus;
import java.util.Set;

public record UserResponse(
        String id,
        String username,
        String email,
        String displayName,
        AccountStatus status,
        Set<String> roles
) {
}

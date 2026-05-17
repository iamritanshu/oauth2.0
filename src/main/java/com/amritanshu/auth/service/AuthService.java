package com.amritanshu.auth.service;

import com.amritanshu.auth.dto.CheckTokenResponse;
import com.amritanshu.auth.dto.TokenRequest;
import com.amritanshu.auth.dto.TokenResponse;

public interface AuthService {

    TokenResponse issueToken(TokenRequest request, String userAgent);

    TokenResponse refresh(TokenRequest request, String userAgent);

    CheckTokenResponse checkToken(String token);

    void logout(String token);
}

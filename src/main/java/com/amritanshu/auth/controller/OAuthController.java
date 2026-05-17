package com.amritanshu.auth.controller;

import com.amritanshu.auth.exception.InvalidGrantException;
import com.amritanshu.auth.service.AuthService;
import com.amritanshu.auth.dto.CheckTokenResponse;
import com.amritanshu.auth.dto.TokenRequest;
import com.amritanshu.auth.dto.TokenResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OAuthController {

    private static final Logger log = LoggerFactory.getLogger(OAuthController.class);

    private final AuthService authService;

    public OAuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/oauth/token")
    public ResponseEntity<TokenResponse> token(@RequestParam Map<String, String> params, HttpServletRequest request) {
        long start = System.currentTimeMillis();
        TokenRequest tokenRequest = new TokenRequest(params.get("grant_type"), params.get("client_id"), params.get("client_secret"), params.get("username"), params.get("password"), params.get("refresh_token"), params.get("scope"));
        TokenResponse response = authService.issueToken(tokenRequest, request.getHeader(HttpHeaders.USER_AGENT));
        long duration = System.currentTimeMillis() - start;
        log.info("POST /oauth/token grantType={} clientId={} username={} completed in {} ms",
                params.get("grant_type"), params.get("client_id"), params.get("username"), duration);
        return ResponseEntity.ok()
                .header("Time-Taken", String.valueOf(duration))
                .body(response);
    }

    @PostMapping("/oauth/check_token")
    public ResponseEntity<CheckTokenResponse> checkToken(@RequestParam("token") String token) {
        return ResponseEntity.ok(authService.checkToken(token));
    }

    @PostMapping("/oauth/logout")
    public ResponseEntity<Void> logout(@RequestParam(value = "token", required = false) String token, @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        authService.logout(resolveToken(token, authorization));
        return ResponseEntity.ok().build();
    }

    private String resolveToken(String token, String authorization) {
        if (StringUtils.hasText(token)) {
            return token;
        }
        if (StringUtils.hasText(authorization) && authorization.toLowerCase().startsWith("bearer ")) {
            return authorization.substring(7);
        }
        throw new InvalidGrantException("Token is required");
    }
}

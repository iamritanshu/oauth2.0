package com.amritanshu.auth.exception;

import org.springframework.http.HttpStatus;

public class BadClientCredentialsException extends AuthException {

    public BadClientCredentialsException() {
        super(HttpStatus.UNAUTHORIZED, "invalid_client", "Bad client credentials");
    }
}

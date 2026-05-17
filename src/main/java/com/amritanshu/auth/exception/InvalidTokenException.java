package com.amritanshu.auth.exception;

import org.springframework.http.HttpStatus;

public class InvalidTokenException extends AuthException {

    public InvalidTokenException(String message) {
        super(HttpStatus.UNAUTHORIZED, "invalid_token", message);
    }
}

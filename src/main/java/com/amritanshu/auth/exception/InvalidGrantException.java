package com.amritanshu.auth.exception;

import org.springframework.http.HttpStatus;

public class InvalidGrantException extends AuthException {

    public InvalidGrantException(String message) {
        super(HttpStatus.BAD_REQUEST, "invalid_grant", message);
    }
}

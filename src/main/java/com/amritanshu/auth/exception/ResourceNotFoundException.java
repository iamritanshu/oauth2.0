package com.amritanshu.auth.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends AuthException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "not_found", message);
    }
}

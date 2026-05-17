package com.amritanshu.auth.exception;

import org.springframework.http.HttpStatus;

public class ResourceConflictException extends AuthException {

    public ResourceConflictException(String message) {
        super(HttpStatus.CONFLICT, "resource_conflict", message);
    }
}

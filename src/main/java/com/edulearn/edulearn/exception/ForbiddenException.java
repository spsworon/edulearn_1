package com.edulearn.edulearn.exception;

import org.springframework.http.HttpStatus;

/** Thrown when a logged-in user tries something their role is not allowed to do (HTTP 403). */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.FORBIDDEN;
    }
}

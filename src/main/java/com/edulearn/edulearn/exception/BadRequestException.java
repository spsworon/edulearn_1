package com.edulearn.edulearn.exception;

import org.springframework.http.HttpStatus;

/** Thrown when the request breaks a business rule, e.g. duplicate email (HTTP 400). */
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}

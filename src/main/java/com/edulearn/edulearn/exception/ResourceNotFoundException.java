package com.edulearn.edulearn.exception;

import org.springframework.http.HttpStatus;

/** Thrown when a user, course or enrollment id does not exist (HTTP 404). */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}

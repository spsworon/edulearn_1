package com.edulearn.edulearn.exception;

import org.springframework.http.HttpStatus;

/**
 * Parent class of all our own exceptions.
 *
 * OOP - ABSTRACTION + POLYMORPHISM:
 * every child exception decides its own HTTP status by overriding
 * getStatus(). The GlobalExceptionHandler only needs to call
 * ex.getStatus() and the correct child method runs.
 */
public abstract class ApiException extends RuntimeException {

    public ApiException(String message) {
        super(message);
    }

    public abstract HttpStatus getStatus();
}

package com.edulearn.edulearn.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

/**
 * EXCEPTION HANDLING in one place.
 * Whenever a controller or service throws an exception, it comes here
 * and is turned into a clean JSON message like:
 *   { "status": 404, "message": "Course not found" }
 * The frontend shows that message to the user.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // All our own exceptions (404, 400, 401, 403).
    // POLYMORPHISM: ex.getStatus() calls the version of the real child class.
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, Object>> handleApiException(ApiException ex) {
        return buildResponse(ex.getStatus(), ex.getMessage());
    }

    // Errors from @Valid (for example an empty title or a wrong email)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        String message = "Invalid input";
        if (ex.getBindingResult().getFieldError() != null) {
            message = ex.getBindingResult().getFieldError().getDefaultMessage();
        }
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    // Broken JSON or wrong value (for example an unknown role)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleBadJson(HttpMessageNotReadableException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "The request data is not valid");
    }

    // Database rule broken (for example a duplicate value)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDatabase(DataIntegrityViolationException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "This action conflicts with existing data");
    }

    // A page or API address that does not exist
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoPage(NoResourceFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "Page not found");
    }

    // For example a GET request sent to a POST-only address
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleWrongMethod(HttpRequestMethodNotSupportedException ex) {
        return buildResponse(HttpStatus.METHOD_NOT_ALLOWED, "This action is not supported");
    }

    // Anything we did not expect. We do NOT send internal details to the browser.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOther(Exception ex) {
        System.out.println("Unexpected error: " + ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.");
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", status.value());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}

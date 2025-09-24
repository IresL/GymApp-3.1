package com.gym.gymapp.web;

import com.gym.gymapp.exception.AuthException;
import com.gym.gymapp.exception.NotFoundException;
import com.gym.gymapp.exception.ValidationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Optional;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorBody(Instant timestamp, int status, String error, String message, String path) {}

    private ResponseEntity<ErrorBody> build(HttpStatus status, String message, String path) {
        return ResponseEntity.status(status).body(
                new ErrorBody(Instant.now(), status.value(), status.getReasonPhrase(), message, path)
        );
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorBody> handleValidation(ValidationException ex, org.springframework.web.context.request.WebRequest req) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req.getDescription(false));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorBody> handleBeanValidation(MethodArgumentNotValidException ex, org.springframework.web.context.request.WebRequest req) {
        String msg = Optional.ofNullable(ex.getBindingResult())
                .map(b -> b.getFieldErrors().toString())
                .orElse("Validation failed");
        return build(HttpStatus.BAD_REQUEST, msg, req.getDescription(false));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorBody> handleNotReadable(HttpMessageNotReadableException ex, org.springframework.web.context.request.WebRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Malformed JSON or wrong data format", req.getDescription(false));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorBody> handleMissingHeader(MissingRequestHeaderException ex, org.springframework.web.context.request.WebRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Missing header: " + ex.getHeaderName(), req.getDescription(false));
    }

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ErrorBody> handleAuth(AuthException ex, org.springframework.web.context.request.WebRequest req) {
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), req.getDescription(false));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorBody> handleNotFound(NotFoundException ex, org.springframework.web.context.request.WebRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req.getDescription(false));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorBody> handleConflict(DataIntegrityViolationException ex, org.springframework.web.context.request.WebRequest req) {
        return build(HttpStatus.CONFLICT, "Constraint violation", req.getDescription(false));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorBody> handleIllegal(IllegalArgumentException ex, org.springframework.web.context.request.WebRequest req) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req.getDescription(false));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorBody> handleAll(Exception ex, org.springframework.web.context.request.WebRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", req.getDescription(false));
    }
}

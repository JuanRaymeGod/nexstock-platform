package com.nexstock.inventory.exception;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    public record ErrorDetail(String field, String message) {}

    public record ErrorBody(
            LocalDateTime timestamp,
            int status,
            String error,
            String message,
            List<ErrorDetail> errors
            ) {}

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorBody> notFound(ResourceNotFoundException ex) {
        return response(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
    }

    @ExceptionHandler({
        BusinessRuleException.class,
        IllegalArgumentException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        MissingServletRequestParameterException.class
    })
    public ResponseEntity<ErrorBody> badRequest(Exception ex) {
        String message = (ex instanceof BusinessRuleException || ex instanceof IllegalArgumentException)
                ? ex.getMessage()
                : "Invalid request format or parameter.";
        return response(HttpStatus.BAD_REQUEST, message, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorBody> validation(MethodArgumentNotValidException ex) {
        List<ErrorDetail> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new ErrorDetail(
                        e.getField(),
                        Objects.requireNonNullElse(e.getDefaultMessage(), "Invalid value")
                ))
                .toList();
        String message = errors.isEmpty()
                ? "Invalid request."
                : errors.get(0).field() + ": " + errors.get(0).message();
        return response(HttpStatus.BAD_REQUEST, message, errors);
    }

    @ExceptionHandler({DataIntegrityViolationException.class, ObjectOptimisticLockingFailureException.class})
    public ResponseEntity<ErrorBody> conflict(Exception ex) {
        return response(HttpStatus.CONFLICT, "The operation conflicts with existing or concurrent data.", List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorBody> unexpected(Exception ex) {
        log.error("Unhandled exception in inventory-service", ex);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected server error occurred.", List.of());
    }

    private ResponseEntity<ErrorBody> response(HttpStatus status,
            String message,
            List<ErrorDetail> errors) {
        ErrorBody body = new ErrorBody(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                errors
        );
        return ResponseEntity.status(status).body(body);
    }
}

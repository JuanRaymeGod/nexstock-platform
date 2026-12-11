package com.nexstock.catalog.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ApiError(
    int status,
    String message,
    LocalDateTime timestamp,
    List<FieldError> errors
) {
    public record FieldError(String field, String message) {}
}

package com.axon.catalog.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global exception handler providing TMF-style error responses.
 * Error response format:
 * {
 *   "code": "...",
 *   "reason": "...",
 *   "message": "...",
 *   "status": "...",
 *   "referenceError": "...",
 *   "@type": "Error",
 *   "timestamp": "..."
 * }
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException ex, WebRequest request) {
        Map<String, Object> errorBody = buildErrorResponse(
                "ERR-0001",
                "Bad Request",
                ex.getMessage(),
                String.valueOf(HttpStatus.BAD_REQUEST.value()),
                request.getDescription(false)
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorBody);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalState(
            IllegalStateException ex, WebRequest request) {
        Map<String, Object> errorBody = buildErrorResponse(
                "ERR-0002",
                "Conflict",
                ex.getMessage(),
                String.valueOf(HttpStatus.CONFLICT.value()),
                request.getDescription(false)
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorBody);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(
            RuntimeException ex, WebRequest request) {
        Map<String, Object> errorBody = buildErrorResponse(
                "ERR-0003",
                "Internal Server Error",
                ex.getMessage(),
                String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                request.getDescription(false)
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorBody);
    }

    private Map<String, Object> buildErrorResponse(
            String code, String reason, String message, String status, String referenceError) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("code", code);
        error.put("reason", reason);
        error.put("message", message);
        error.put("status", status);
        error.put("referenceError", referenceError);
        error.put("@type", "Error");
        error.put("timestamp", OffsetDateTime.now().toString());
        return error;
    }
}

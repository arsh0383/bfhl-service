package com.bfhl.exception;

import com.bfhl.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Centralised exception handler for the BFHL service.
 * Catches all exception types and returns a consistent {@link ErrorResponse}.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ---------------------------------------------------------------
    //  Custom application exception
    // ---------------------------------------------------------------

    @ExceptionHandler(BfhlException.class)
    public ResponseEntity<ErrorResponse> handleBfhlException(BfhlException ex) {
        log.error("BfhlException: {}", ex.getMessage());
        return buildResponse(ex.getStatus(), ex.getStatus().getReasonPhrase(), ex.getMessage());
    }

    // ---------------------------------------------------------------
    //  Bean validation failures (@Valid)
    // ---------------------------------------------------------------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.error("Validation failed: {}", details);
        return buildResponse(HttpStatus.BAD_REQUEST, "Validation Failed", details);
    }

    // ---------------------------------------------------------------
    //  Malformed / unreadable JSON body
    // ---------------------------------------------------------------

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex) {
        log.error("Malformed request body: {}", ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, "Malformed Request",
                "Request body is missing or contains invalid JSON.");
    }

    // ---------------------------------------------------------------
    //  Illegal argument (e.g. unexpected data format)
    // ---------------------------------------------------------------

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        log.error("IllegalArgumentException: {}", ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, "Invalid Argument", ex.getMessage());
    }

    // ---------------------------------------------------------------
    //  Catch-all
    // ---------------------------------------------------------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "An unexpected error occurred. Please try again later.");
    }

    // ---------------------------------------------------------------
    //  Helper
    // ---------------------------------------------------------------

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status,
                                                         String error,
                                                         String message) {
        ErrorResponse body = ErrorResponse.builder()
                .isSuccess(false)
                .status(status.value())
                .error(error)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(status).body(body);
    }
}

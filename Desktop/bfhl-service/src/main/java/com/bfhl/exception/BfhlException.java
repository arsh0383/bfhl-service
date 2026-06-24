package com.bfhl.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom application exception for BFHL service errors.
 * Carries an HTTP status code so the global handler can respond correctly.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BfhlException extends RuntimeException {

    private final HttpStatus status;

    public BfhlException(String message) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST;
    }

    public BfhlException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public BfhlException(String message, Throwable cause) {
        super(message, cause);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public HttpStatus getStatus() {
        return status;
    }
}

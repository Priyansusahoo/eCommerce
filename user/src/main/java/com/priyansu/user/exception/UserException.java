package com.priyansu.user.exception;

import org.springframework.http.HttpStatus;

public abstract class UserException extends RuntimeException {
    private final HttpStatus status;

    public UserException(HttpStatus httpStatus, String message) {
        super(message);
        this.status = httpStatus;
    }

    public UserException(HttpStatus httpStatus, String message, Throwable cause) {
        super(message, cause);
        this.status = httpStatus;
    }

    public HttpStatus getStatus() {
        return status;
    }
}

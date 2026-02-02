package com.priyansu.user.exception;

import org.springframework.http.HttpStatus;

public class UserAlreadyExistsException extends UserException {
    public UserAlreadyExistsException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}

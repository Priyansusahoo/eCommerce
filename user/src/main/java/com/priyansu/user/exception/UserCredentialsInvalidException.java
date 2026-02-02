package com.priyansu.user.exception;

import org.springframework.http.HttpStatus;

public class UserCredentialsInvalidException extends UserException {
    public UserCredentialsInvalidException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}

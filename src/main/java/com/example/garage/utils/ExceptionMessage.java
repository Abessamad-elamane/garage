package com.example.garage.utils;

import org.springframework.http.HttpStatus;

public class ExceptionMessage extends RuntimeException {

    private final HttpStatus status;
    public ExceptionMessage(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}

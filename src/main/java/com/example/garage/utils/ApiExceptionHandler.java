package com.example.garage.utils;

import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ExceptionMessage.class)
    public ProblemDetail handle(ExceptionMessage ex) {
        return ProblemDetail.forStatusAndDetail(
                ex.getStatus(),
                ex.getMessage()
        );
    }
}

package com.services.com.RealUser.Advice;

import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
@Data
public class ApiError {
    private LocalDateTime timeStamp;
    private String  Message;
    private HttpStatus statusCode;

    public ApiError(String message, HttpStatus statusCode) {
        Message = message;
        this.statusCode = statusCode;
    }
}


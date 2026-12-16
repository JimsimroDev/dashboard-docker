package com.dashboarddocker.infrastructure.exceptionhandler;

public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}

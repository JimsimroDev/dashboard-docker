package com.dashboarddocker.infrastructure.exceptionhandler;

import com.dashboarddocker.domain.exception.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class ControllerAdvisor {

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ExceptionResponse> handleDomainException(DomainException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("message", ex.getMessage());
        ExceptionResponse response = ExceptionResponse.builder()
                .timestamp(Instant.now())
                .path(ex.getLocalizedMessage())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .status(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .errors(errors)
                .build();
        return ResponseEntity.badRequest().body(response);
    }
}
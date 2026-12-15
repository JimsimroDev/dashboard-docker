package com.dashboarddocker.infrastructure.exceptionhandler;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.Map;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExceptionResponse {
    private final Instant timestamp;
    private final String path;
    private final String error;
    private final int status;
    private final String message;
    private final Map<String, String> errors;
}
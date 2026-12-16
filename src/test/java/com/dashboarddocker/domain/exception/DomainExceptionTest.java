package com.dashboarddocker.domain.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DomainExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {
        DomainException exception = new DomainException("Test error message");

        assertEquals("Test error message", exception.getMessage());
    }

    @Test
    void shouldCreateExceptionWithMessageAndCause() {
        Throwable cause = new RuntimeException("Cause");
        DomainException exception = new DomainException("Test error message", cause);

        assertEquals("Test error message", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }
}
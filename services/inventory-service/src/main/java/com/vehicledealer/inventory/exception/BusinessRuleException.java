package com.vehicledealer.inventory.exception;

import org.springframework.http.HttpStatus;

// Base para exceções de regra de negócio
public class BusinessRuleException extends RuntimeException {
    private final HttpStatus status;

    public BusinessRuleException(String message) {
        super(message);
        this.status = HttpStatus.CONFLICT; // Default para erro de negócio
    }

    public BusinessRuleException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}

package com.vehicledealer.core.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BusinessRuleException {

    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}

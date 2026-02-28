package com.vehicledealer.inventory.exception;

public class BusinessRuleException extends com.vehicledealer.core.exception.BusinessRuleException {

    public BusinessRuleException(String message) {
        super(message);
    }

    public BusinessRuleException(String message, org.springframework.http.HttpStatus status) {
        super(message, status);
    }
}

package com.example.smartparking.exception;

import org.springframework.http.HttpStatus;

/**
 * Violazione di una regola di business (es. eliminare un posto occupato).
 */
public class BusinessRuleException extends SmartParkingException {

    public BusinessRuleException(String message) {
        super(HttpStatus.CONFLICT, "Operazione non consentita", message);
    }
}

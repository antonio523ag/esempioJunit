package com.example.smartparking.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends SmartParkingException {

    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, "Risorsa già esistente", message);
    }
}

package com.example.smartparking.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends SmartParkingException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "Risorsa non trovata", message);
    }

    public static ResourceNotFoundException of(String resource, Object id) {
        return new ResourceNotFoundException(resource + " con identificativo '" + id + "' non trovato");
    }
}

package com.example.smartparking.exception;

import org.springframework.http.HttpStatus;

/**
 * Richiesta sintatticamente valida ma semanticamente errata (es. intervallo di date invertito).
 */
public class InvalidRequestException extends SmartParkingException {

    public InvalidRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, "Richiesta non valida", message);
    }
}

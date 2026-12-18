package com.example.smartparking.exception;

import org.springframework.http.HttpStatus;

/**
 * Base delle eccezioni di dominio: ciascuna conosce lo status HTTP e il titolo
 * con cui il {@link GlobalExceptionHandler} la trasforma in {@code ProblemDetail}.
 */
public abstract class SmartParkingException extends RuntimeException {

    private final HttpStatus status;
    private final String title;

    protected SmartParkingException(HttpStatus status, String title, String message) {
        super(message);
        this.status = status;
        this.title = title;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }
}

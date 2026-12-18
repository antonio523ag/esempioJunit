package com.example.smartparking.exception;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public class InvalidParkingTimeException extends SmartParkingException {

    public InvalidParkingTimeException(LocalDateTime entryTime, LocalDateTime exitTime) {
        super(HttpStatus.BAD_REQUEST, "Orario di sosta non valido",
                "L'orario di uscita (" + exitTime + ") è precedente all'orario di ingresso (" + entryTime + ")");
    }
}

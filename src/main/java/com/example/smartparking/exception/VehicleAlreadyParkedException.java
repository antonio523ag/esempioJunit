package com.example.smartparking.exception;

import org.springframework.http.HttpStatus;

public class VehicleAlreadyParkedException extends SmartParkingException {

    public VehicleAlreadyParkedException(String licensePlate) {
        super(HttpStatus.CONFLICT, "Veicolo già presente",
                "La targa " + licensePlate + " ha già una sosta attiva");
    }
}

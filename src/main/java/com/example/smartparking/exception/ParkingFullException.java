package com.example.smartparking.exception;

import com.example.smartparking.entity.VehicleType;
import org.springframework.http.HttpStatus;

public class ParkingFullException extends SmartParkingException {

    public ParkingFullException(VehicleType vehicleType) {
        super(HttpStatus.CONFLICT, "Parcheggio pieno",
                "Nessun posto libero disponibile per veicoli di tipo " + vehicleType);
    }
}

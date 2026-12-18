package com.example.smartparking.dto.parking;

import com.example.smartparking.entity.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CheckInRequest(
        @NotBlank(message = "La targa è obbligatoria")
        @Pattern(regexp = ParkingValidation.LICENSE_PLATE_REGEX, message = ParkingValidation.LICENSE_PLATE_MESSAGE)
        String licensePlate,

        @NotNull(message = "Il tipo di veicolo è obbligatorio")
        VehicleType vehicleType
) {
}

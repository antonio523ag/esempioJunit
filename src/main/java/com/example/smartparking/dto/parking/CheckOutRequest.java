package com.example.smartparking.dto.parking;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CheckOutRequest(
        @NotBlank(message = "La targa è obbligatoria")
        @Pattern(regexp = ParkingValidation.LICENSE_PLATE_REGEX, message = ParkingValidation.LICENSE_PLATE_MESSAGE)
        String licensePlate
) {
}

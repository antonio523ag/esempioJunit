package com.example.smartparking.dto.spot;

import com.example.smartparking.dto.parking.ParkingValidation;
import com.example.smartparking.entity.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ParkingSpotRequest(
        @NotBlank(message = "Il codice del posto è obbligatorio")
        @Pattern(regexp = ParkingValidation.SPOT_CODE_REGEX, message = ParkingValidation.SPOT_CODE_MESSAGE)
        String code,

        @NotNull(message = "Il tipo di veicolo è obbligatorio")
        VehicleType vehicleType
) {
}

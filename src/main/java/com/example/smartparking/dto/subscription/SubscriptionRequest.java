package com.example.smartparking.dto.subscription;

import com.example.smartparking.dto.parking.ParkingValidation;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record SubscriptionRequest(
        @NotNull(message = "L'utente è obbligatorio")
        @Positive(message = "Id utente non valido")
        Long userId,

        @NotBlank(message = "La targa è obbligatoria")
        @Pattern(regexp = ParkingValidation.LICENSE_PLATE_REGEX, message = ParkingValidation.LICENSE_PLATE_MESSAGE)
        String licensePlate,

        @NotNull(message = "La data di inizio è obbligatoria")
        LocalDate validFrom,

        @NotNull(message = "La data di fine è obbligatoria")
        LocalDate validUntil
) {

    @AssertTrue(message = "La data di fine deve essere uguale o successiva alla data di inizio")
    public boolean isPeriodValid() {
        return validFrom == null || validUntil == null || !validUntil.isBefore(validFrom);
    }
}

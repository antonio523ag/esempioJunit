package com.example.smartparking.dto.tariff;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TariffRequest(
        @NotNull(message = "La tariffa oraria è obbligatoria")
        @Positive(message = "La tariffa oraria deve essere positiva")
        @Digits(integer = 6, fraction = 2, message = "Massimo 2 decimali")
        BigDecimal hourlyRate
) {
}

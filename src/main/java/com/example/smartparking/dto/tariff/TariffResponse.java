package com.example.smartparking.dto.tariff;

import com.example.smartparking.entity.VehicleType;

import java.math.BigDecimal;

public record TariffResponse(VehicleType vehicleType, BigDecimal hourlyRate) {
}

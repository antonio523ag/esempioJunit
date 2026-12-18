package com.example.smartparking.dto.parking;

import com.example.smartparking.entity.SessionStatus;
import com.example.smartparking.entity.VehicleType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ParkingSessionResponse(
        Long id,
        String licensePlate,
        VehicleType vehicleType,
        String spotCode,
        String username,
        LocalDateTime entryTime,
        LocalDateTime exitTime,
        BigDecimal totalCost,
        SessionStatus status
) {
}

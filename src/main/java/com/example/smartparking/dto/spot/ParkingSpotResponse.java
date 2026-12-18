package com.example.smartparking.dto.spot;

import com.example.smartparking.entity.SpotStatus;
import com.example.smartparking.entity.VehicleType;

public record ParkingSpotResponse(Long id, String code, VehicleType vehicleType, SpotStatus status) {
}

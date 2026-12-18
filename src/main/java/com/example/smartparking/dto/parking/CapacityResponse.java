package com.example.smartparking.dto.parking;

import com.example.smartparking.entity.VehicleType;

import java.util.List;

/**
 * Capienza in tempo reale, complessiva e per tipologia di veicolo.
 */
public record CapacityResponse(
        long totalSpots,
        long free,
        long occupied,
        long maintenance,
        List<ByVehicleType> byVehicleType
) {

    public record ByVehicleType(VehicleType vehicleType, long total, long free, long occupied, long maintenance) {
    }
}

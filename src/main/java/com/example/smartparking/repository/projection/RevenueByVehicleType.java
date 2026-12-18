package com.example.smartparking.repository.projection;

import com.example.smartparking.entity.VehicleType;

import java.math.BigDecimal;

/**
 * Risultato della query JPQL "constructor expression" per il report incassi.
 */
public record RevenueByVehicleType(VehicleType vehicleType, Long sessions, BigDecimal revenue) {

    public RevenueByVehicleType {
        sessions = sessions == null ? 0L : sessions;
        revenue = revenue == null ? BigDecimal.ZERO : revenue;
    }
}

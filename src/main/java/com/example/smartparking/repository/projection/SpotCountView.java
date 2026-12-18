package com.example.smartparking.repository.projection;

import com.example.smartparking.entity.SpotStatus;
import com.example.smartparking.entity.VehicleType;

/**
 * Proiezione per il conteggio dei posti raggruppati per tipologia e stato.
 */
public interface SpotCountView {

    VehicleType getVehicleType();

    SpotStatus getStatus();

    Long getTotal();
}

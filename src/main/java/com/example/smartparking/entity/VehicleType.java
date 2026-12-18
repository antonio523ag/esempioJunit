package com.example.smartparking.entity;

import java.math.BigDecimal;

/**
 * Tipologie di veicolo con la relativa tariffa oraria di default (EUR/h).
 * La tariffa effettiva è configurabile dall'ADMIN tramite la tabella {@code tariffs};
 * questi valori sono il fallback se la tariffa non è presente a DB.
 */
public enum VehicleType {
    MOTO(new BigDecimal("1.50")),
    AUTO(new BigDecimal("3.00")),
    FURGONE(new BigDecimal("4.50"));

    private final BigDecimal defaultHourlyRate;

    VehicleType(BigDecimal defaultHourlyRate) {
        this.defaultHourlyRate = defaultHourlyRate;
    }

    public BigDecimal getDefaultHourlyRate() {
        return defaultHourlyRate;
    }
}

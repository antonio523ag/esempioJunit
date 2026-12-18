package com.example.smartparking.dto.parking;

/**
 * Costanti di validazione condivise dai DTO di parcheggio.
 */
public final class ParkingValidation {

    /** 4-12 caratteri alfanumerici; spazi e trattini sono ammessi e vengono rimossi in normalizzazione. */
    public static final String LICENSE_PLATE_REGEX = "^[A-Za-z0-9][A-Za-z0-9 -]{2,10}[A-Za-z0-9]$";
    public static final String LICENSE_PLATE_MESSAGE = "Targa non valida (4-12 caratteri alfanumerici)";

    /** Codice posto nel formato LETTERA-NUMERO, es. A-01. */
    public static final String SPOT_CODE_REGEX = "^[A-Z]-\\d{2,3}$";
    public static final String SPOT_CODE_MESSAGE = "Codice posto non valido (formato atteso: A-01)";

    private ParkingValidation() {
    }
}

package com.example.smartparking.service;

import java.util.Locale;

/**
 * Normalizzazione delle targhe: maiuscolo, senza spazi né trattini ("ab 123-cd" -> "AB123CD").
 * Garantisce che la stessa targa scritta in modi diversi venga riconosciuta come uguale.
 */
public final class LicensePlates {

    private LicensePlates() {
    }

    public static String normalize(String licensePlate) {
        if (licensePlate == null) {
            throw new IllegalArgumentException("La targa non può essere null");
        }
        return licensePlate.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }
}

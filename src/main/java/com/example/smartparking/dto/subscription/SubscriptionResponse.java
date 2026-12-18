package com.example.smartparking.dto.subscription;

import java.time.LocalDate;

public record SubscriptionResponse(
        Long id,
        Long userId,
        String username,
        String licensePlate,
        LocalDate validFrom,
        LocalDate validUntil,
        boolean active
) {
}

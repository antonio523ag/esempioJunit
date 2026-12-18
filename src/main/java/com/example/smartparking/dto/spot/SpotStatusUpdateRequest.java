package com.example.smartparking.dto.spot;

import com.example.smartparking.entity.SpotStatus;
import jakarta.validation.constraints.NotNull;

public record SpotStatusUpdateRequest(
        @NotNull(message = "Lo stato è obbligatorio") SpotStatus status
) {
}

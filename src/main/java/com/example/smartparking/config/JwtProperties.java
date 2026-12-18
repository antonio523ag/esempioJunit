package com.example.smartparking.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Proprietà JWT lette da {@code app.jwt.*}.
 *
 * @param secret     chiave HMAC in Base64 (almeno 256 bit)
 * @param expiration durata di validità del token (es. {@code 1h}, {@code 30m})
 * @param issuer     valore del claim {@code iss}
 */
@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        @NotBlank String secret,
        @NotNull Duration expiration,
        @NotBlank String issuer
) {
}

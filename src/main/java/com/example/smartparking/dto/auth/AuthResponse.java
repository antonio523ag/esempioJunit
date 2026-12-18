package com.example.smartparking.dto.auth;

/**
 * @param accessToken JWT firmato
 * @param tokenType   sempre {@code Bearer}
 * @param expiresIn   validità del token in secondi
 * @param role        ruolo dell'utente (es. {@code ROLE_ADMIN})
 */
public record AuthResponse(String accessToken, String tokenType, long expiresIn, String role) {

    public static AuthResponse bearer(String token, long expiresIn, String role) {
        return new AuthResponse(token, "Bearer", expiresIn, role);
    }
}

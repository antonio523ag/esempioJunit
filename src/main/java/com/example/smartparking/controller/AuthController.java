package com.example.smartparking.controller;

import com.example.smartparking.dto.auth.AuthResponse;
import com.example.smartparking.dto.auth.LoginRequest;
import com.example.smartparking.dto.auth.RegisterRequest;
import com.example.smartparking.dto.user.UserResponse;
import com.example.smartparking.facade.AuthFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthFacade authFacade;

    /** Endpoint pubblico: crea sempre un utente ROLE_USER. */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authFacade.register(request);
    }

    /** Endpoint pubblico: restituisce accessToken, tokenType, expiresIn, role. */
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authFacade.login(request);
    }

    /** Profilo dell'utente autenticato. */
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal UserDetails principal) {
        return authFacade.me(principal.getUsername());
    }
}

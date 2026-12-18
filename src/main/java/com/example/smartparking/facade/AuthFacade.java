package com.example.smartparking.facade;

import com.example.smartparking.dto.auth.AuthResponse;
import com.example.smartparking.dto.auth.LoginRequest;
import com.example.smartparking.dto.auth.RegisterRequest;
import com.example.smartparking.dto.user.UserResponse;
import com.example.smartparking.mapper.UserMapper;
import com.example.smartparking.security.JwtService;
import com.example.smartparking.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/**
 * Orchestrazione di registrazione e login: autenticazione, emissione JWT e mapping DTO.
 */
@Component
@RequiredArgsConstructor
public class AuthFacade {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final UserMapper userMapper;

    public UserResponse register(RegisterRequest request) {
        return userMapper.toResponse(
                userService.registerUser(request.username().trim(), request.email(), request.password()));
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserDetails principal = (UserDetails) authentication.getPrincipal();

        String role = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse(null);

        return AuthResponse.bearer(jwtService.generateToken(principal), jwtService.getExpirationSeconds(), role);
    }

    public UserResponse me(String username) {
        return userMapper.toResponse(userService.getByUsername(username));
    }
}

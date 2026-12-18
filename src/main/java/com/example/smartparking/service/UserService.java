package com.example.smartparking.service;

import com.example.smartparking.entity.Role;
import com.example.smartparking.entity.RoleName;
import com.example.smartparking.entity.User;
import com.example.smartparking.exception.DuplicateResourceException;
import com.example.smartparking.exception.ResourceNotFoundException;
import com.example.smartparking.repository.RoleRepository;
import com.example.smartparking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /** La registrazione pubblica crea sempre un utente con ROLE_USER. */
    @Transactional
    public User registerUser(String username, String email, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username '" + username + "' già in uso");
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email '" + normalizedEmail + "' già registrata");
        }
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new IllegalStateException("Ruolo ROLE_USER non configurato"));

        User user = User.builder()
                .username(username)
                .email(normalizedEmail)
                .password(passwordEncoder.encode(rawPassword))
                .role(userRole)
                .enabled(true)
                .build();
        return userRepository.save(user);
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> ResourceNotFoundException.of("Utente", username));
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Utente", id));
    }
}

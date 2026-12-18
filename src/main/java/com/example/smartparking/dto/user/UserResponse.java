package com.example.smartparking.dto.user;

import com.example.smartparking.entity.RoleName;

public record UserResponse(Long id, String username, String email, RoleName role, boolean enabled) {
}

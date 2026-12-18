package com.example.smartparking.repository;

import com.example.smartparking.entity.Role;
import com.example.smartparking.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}

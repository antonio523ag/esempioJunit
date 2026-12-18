package com.example.smartparking.repository;

import com.example.smartparking.entity.Tariff;
import com.example.smartparking.entity.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TariffRepository extends JpaRepository<Tariff, Long> {

    Optional<Tariff> findByVehicleType(VehicleType vehicleType);
}

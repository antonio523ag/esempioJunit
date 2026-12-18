package com.example.smartparking.service;

import com.example.smartparking.entity.Tariff;
import com.example.smartparking.entity.VehicleType;
import com.example.smartparking.repository.TariffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

/**
 * Gestione delle tariffe orarie configurabili. Se una tipologia non ha tariffa a DB
 * si usa il default definito in {@link VehicleType}.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TariffService {

    private final TariffRepository tariffRepository;

    public BigDecimal getHourlyRate(VehicleType vehicleType) {
        return tariffRepository.findByVehicleType(vehicleType)
                .map(Tariff::getHourlyRate)
                .orElse(vehicleType.getDefaultHourlyRate());
    }

    /** Una riga per ogni tipologia, anche se non ancora salvata a DB. */
    public List<Tariff> findAll() {
        return Arrays.stream(VehicleType.values())
                .map(type -> tariffRepository.findByVehicleType(type)
                        .orElseGet(() -> Tariff.builder()
                                .vehicleType(type)
                                .hourlyRate(type.getDefaultHourlyRate())
                                .build()))
                .toList();
    }

    @Transactional
    public Tariff updateHourlyRate(VehicleType vehicleType, BigDecimal hourlyRate) {
        Tariff tariff = tariffRepository.findByVehicleType(vehicleType)
                .orElseGet(() -> Tariff.builder().vehicleType(vehicleType).build());
        tariff.setHourlyRate(hourlyRate.setScale(2, RoundingMode.HALF_UP));
        return tariffRepository.save(tariff);
    }
}

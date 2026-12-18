package com.example.smartparking.service;

import com.example.smartparking.entity.ParkingSpot;
import com.example.smartparking.entity.SpotStatus;
import com.example.smartparking.exception.BusinessRuleException;
import com.example.smartparking.exception.DuplicateResourceException;
import com.example.smartparking.exception.ResourceNotFoundException;
import com.example.smartparking.repository.ParkingSessionRepository;
import com.example.smartparking.repository.ParkingSpotRepository;
import com.example.smartparking.repository.projection.SpotCountView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestione anagrafica dei posti auto (ADMIN) e lettura della capienza.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ParkingSpotService {

    private final ParkingSpotRepository spotRepository;
    private final ParkingSessionRepository sessionRepository;

    public List<ParkingSpot> findAll() {
        return spotRepository.findAllByOrderByCodeAsc();
    }

    public ParkingSpot getById(Long id) {
        return spotRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Posto auto", id));
    }

    public List<SpotCountView> countByVehicleTypeAndStatus() {
        return spotRepository.countGroupedByVehicleTypeAndStatus();
    }

    @Transactional
    public ParkingSpot create(ParkingSpot spot) {
        if (spotRepository.existsByCode(spot.getCode())) {
            throw new DuplicateResourceException("Esiste già un posto con codice " + spot.getCode());
        }
        spot.setStatus(SpotStatus.FREE);
        return spotRepository.save(spot);
    }

    /**
     * Consente solo le transizioni FREE <-> MAINTENANCE: lo stato OCCUPIED è gestito
     * esclusivamente da ingresso/uscita per restare coerente con le sessioni attive.
     */
    @Transactional
    public ParkingSpot updateStatus(Long id, SpotStatus newStatus) {
        ParkingSpot spot = getById(id);
        if (newStatus == SpotStatus.OCCUPIED) {
            throw new BusinessRuleException("Lo stato OCCUPIED è assegnato solo tramite registrazione di un ingresso");
        }
        if (spot.getStatus() == SpotStatus.OCCUPIED) {
            throw new BusinessRuleException("Il posto " + spot.getCode() + " è occupato: registrare prima l'uscita");
        }
        spot.setStatus(newStatus);
        return spot;
    }

    @Transactional
    public void delete(Long id) {
        ParkingSpot spot = getById(id);
        if (spot.getStatus() == SpotStatus.OCCUPIED) {
            throw new BusinessRuleException("Impossibile eliminare il posto " + spot.getCode() + ": è occupato");
        }
        if (sessionRepository.existsBySpotId(id)) {
            throw new BusinessRuleException("Impossibile eliminare il posto " + spot.getCode()
                    + ": ha uno storico di soste. Metterlo in MAINTENANCE");
        }
        spotRepository.delete(spot);
    }
}

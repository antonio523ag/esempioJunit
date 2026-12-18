package com.example.smartparking.service;

import com.example.smartparking.entity.ParkingSession;
import com.example.smartparking.entity.ParkingSpot;
import com.example.smartparking.entity.SessionStatus;
import com.example.smartparking.entity.SpotStatus;
import com.example.smartparking.entity.User;
import com.example.smartparking.entity.VehicleType;
import com.example.smartparking.exception.ParkingFullException;
import com.example.smartparking.exception.ResourceNotFoundException;
import com.example.smartparking.exception.VehicleAlreadyParkedException;
import com.example.smartparking.repository.ParkingSessionRepository;
import com.example.smartparking.repository.ParkingSpotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Logica di business di ingresso e uscita dei veicoli.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ParkingService {

    private final ParkingSpotRepository spotRepository;
    private final ParkingSessionRepository sessionRepository;
    private final SubscriptionService subscriptionService;
    private final TariffService tariffService;
    private final TariffCalculatorService tariffCalculator;
    private final Clock clock;

    /**
     * Registra l'ingresso: la targa non deve avere una sosta ACTIVE, si assegna il primo
     * posto FREE compatibile (ordine per codice) e lo si marca OCCUPIED.
     *
     * @param registeredBy account che registra l'ingresso (utente stesso o operatore)
     */
    @Transactional
    public ParkingSession checkIn(String licensePlate, VehicleType vehicleType, User registeredBy) {
        String plate = LicensePlates.normalize(licensePlate);

        if (sessionRepository.existsByLicensePlateAndStatus(plate, SessionStatus.ACTIVE)) {
            throw new VehicleAlreadyParkedException(plate);
        }

        ParkingSpot spot = spotRepository
                .findFirstByVehicleTypeAndStatusOrderByCodeAsc(vehicleType, SpotStatus.FREE)
                .orElseThrow(() -> new ParkingFullException(vehicleType));
        spot.setStatus(SpotStatus.OCCUPIED);

        ParkingSession session = ParkingSession.builder()
                .licensePlate(plate)
                .vehicleType(vehicleType)
                .entryTime(LocalDateTime.now(clock))
                .status(SessionStatus.ACTIVE)
                .spot(spot)
                .user(registeredBy)
                .build();

        ParkingSession saved = sessionRepository.save(session);
        log.info("Ingresso registrato: targa={} posto={}", plate, spot.getCode());
        return saved;
    }

    /**
     * Registra l'uscita della targa e calcola il costo.
     *
     * @param ownerUsername se valorizzato, la sosta deve appartenere a questo utente (ROLE_USER);
     *                      {@code null} per operatori/admin che possono chiudere qualsiasi sosta
     */
    @Transactional
    public ParkingSession checkOut(String licensePlate, String ownerUsername) {
        String plate = LicensePlates.normalize(licensePlate);

        ParkingSession session = (ownerUsername == null
                ? sessionRepository.findByLicensePlateAndStatus(plate, SessionStatus.ACTIVE)
                : sessionRepository.findByLicensePlateAndStatusAndUserUsername(plate, SessionStatus.ACTIVE, ownerUsername))
                .orElseThrow(() -> new ResourceNotFoundException("Nessuna sosta attiva per la targa " + plate));

        return completeSession(session, LocalDateTime.now(clock));
    }

    /**
     * Chiude la sessione: verifica abbonamento, calcola la tariffa, libera il posto.
     */
    ParkingSession completeSession(ParkingSession session, LocalDateTime exitTime) {
        boolean subscribed = subscriptionService.hasActiveSubscription(
                session.getLicensePlate(), exitTime.toLocalDate());
        BigDecimal hourlyRate = tariffService.getHourlyRate(session.getVehicleType());
        BigDecimal cost = tariffCalculator.calculate(hourlyRate, session.getEntryTime(), exitTime, subscribed);

        session.setExitTime(exitTime);
        session.setTotalCost(cost);
        session.setStatus(SessionStatus.COMPLETED);
        session.getSpot().setStatus(SpotStatus.FREE);

        ParkingSession saved = sessionRepository.save(session);
        log.info("Uscita registrata: targa={} posto={} costo={} abbonamento={}",
                session.getLicensePlate(), session.getSpot().getCode(), cost, subscribed);
        return saved;
    }

    public ParkingSession getSession(Long id) {
        return sessionRepository.findWithDetailsById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Sosta", id));
    }

    public List<ParkingSession> getActiveSessions() {
        return sessionRepository.findActiveSessions();
    }

    public List<ParkingSession> getSessionsByUser(String username) {
        return sessionRepository.findByUserUsernameOrderByEntryTimeDesc(username);
    }

    public List<ParkingSession> getAllSessions(SessionStatus status) {
        return status == null
                ? sessionRepository.findAllByOrderByEntryTimeDesc()
                : sessionRepository.findByStatusOrderByEntryTimeDesc(status);
    }
}

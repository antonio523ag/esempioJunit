package com.example.smartparking.service;

import com.example.smartparking.entity.VehicleType;
import com.example.smartparking.exception.InvalidParkingTimeException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Calcolo puro della tariffa di sosta (nessuna dipendenza: ideale per unit test).
 * <p>
 * Regole:
 * <ul>
 *   <li>abbonamento attivo per la targa: costo {@code 0.00};</li>
 *   <li>altrimenti ore di sosta arrotondate per eccesso (ogni ora iniziata si paga intera),
 *       con un minimo di 1 ora, moltiplicate per la tariffa oraria;</li>
 *   <li>il calcolo è continuo su {@link LocalDateTime}: soste oltre le 24 ore o a cavallo
 *       della mezzanotte/mese/anno non hanno trattamenti speciali;</li>
 *   <li>uscita precedente all'ingresso: {@link InvalidParkingTimeException}.</li>
 * </ul>
 */
@Service
public class TariffCalculatorService {

    private static final long SECONDS_PER_HOUR = 3600L;
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.UNNECESSARY);

    /** Calcolo con la tariffa di default della tipologia di veicolo. */
    public BigDecimal calculate(VehicleType vehicleType,
                                LocalDateTime entryTime,
                                LocalDateTime exitTime,
                                boolean activeSubscription) {
        Objects.requireNonNull(vehicleType, "vehicleType");
        return calculate(vehicleType.getDefaultHourlyRate(), entryTime, exitTime, activeSubscription);
    }

    /** Calcolo con una tariffa oraria esplicita (es. quella configurata dall'ADMIN). */
    public BigDecimal calculate(BigDecimal hourlyRate,
                                LocalDateTime entryTime,
                                LocalDateTime exitTime,
                                boolean activeSubscription) {
        Objects.requireNonNull(hourlyRate, "hourlyRate");
        if (hourlyRate.signum() < 0) {
            throw new IllegalArgumentException("La tariffa oraria non può essere negativa");
        }
        long hours = billableHours(entryTime, exitTime);
        if (activeSubscription) {
            return ZERO;
        }
        return hourlyRate.multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Ore fatturabili: ogni ora o frazione d'ora iniziata conta come ora intera (minimo 1).
     */
    public long billableHours(LocalDateTime entryTime, LocalDateTime exitTime) {
        Objects.requireNonNull(entryTime, "entryTime");
        Objects.requireNonNull(exitTime, "exitTime");
        if (exitTime.isBefore(entryTime)) {
            throw new InvalidParkingTimeException(entryTime, exitTime);
        }
        Duration duration = Duration.between(entryTime, exitTime);
        long seconds = duration.getSeconds() + (duration.getNano() > 0 ? 1 : 0);
        long hours = Math.ceilDiv(seconds, SECONDS_PER_HOUR);
        return Math.max(1L, hours);
    }
}

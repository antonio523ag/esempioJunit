package com.example.smartparking.service;

import com.example.smartparking.exception.InvalidRequestException;
import com.example.smartparking.repository.ParkingSessionRepository;
import com.example.smartparking.repository.projection.RevenueByVehicleType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final ParkingSessionRepository sessionRepository;

    /** Incassi delle soste completate con uscita tra {@code from} e {@code to} (estremi inclusi). */
    public List<RevenueByVehicleType> revenueByVehicleType(LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw new InvalidRequestException("Il parametro 'to' deve essere uguale o successivo a 'from'");
        }
        return sessionRepository.sumRevenueByVehicleType(from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }
}

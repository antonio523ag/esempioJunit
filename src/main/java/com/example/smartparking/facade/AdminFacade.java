package com.example.smartparking.facade;

import com.example.smartparking.dto.report.RevenueReportResponse;
import com.example.smartparking.dto.spot.ParkingSpotRequest;
import com.example.smartparking.dto.spot.ParkingSpotResponse;
import com.example.smartparking.dto.spot.SpotStatusUpdateRequest;
import com.example.smartparking.dto.tariff.TariffRequest;
import com.example.smartparking.dto.tariff.TariffResponse;
import com.example.smartparking.entity.VehicleType;
import com.example.smartparking.mapper.ParkingSpotMapper;
import com.example.smartparking.mapper.ReportMapper;
import com.example.smartparking.mapper.TariffMapper;
import com.example.smartparking.service.ParkingSpotService;
import com.example.smartparking.service.ReportService;
import com.example.smartparking.service.TariffService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Orchestrazione delle funzioni amministrative: posti auto, tariffe, report incassi.
 */
@Component
@RequiredArgsConstructor
public class AdminFacade {

    private static final int DEFAULT_REPORT_DAYS = 30;

    private final ParkingSpotService spotService;
    private final TariffService tariffService;
    private final ReportService reportService;
    private final ParkingSpotMapper spotMapper;
    private final TariffMapper tariffMapper;
    private final ReportMapper reportMapper;
    private final Clock clock;

    // ---- Posti auto ----

    public List<ParkingSpotResponse> getSpots() {
        return spotMapper.toResponseList(spotService.findAll());
    }

    public ParkingSpotResponse createSpot(ParkingSpotRequest request) {
        return spotMapper.toResponse(spotService.create(spotMapper.toEntity(request)));
    }

    public ParkingSpotResponse updateSpotStatus(Long id, SpotStatusUpdateRequest request) {
        return spotMapper.toResponse(spotService.updateStatus(id, request.status()));
    }

    public void deleteSpot(Long id) {
        spotService.delete(id);
    }

    // ---- Tariffe ----

    public List<TariffResponse> getTariffs() {
        return tariffMapper.toResponseList(tariffService.findAll());
    }

    public TariffResponse updateTariff(VehicleType vehicleType, TariffRequest request) {
        return tariffMapper.toResponse(tariffService.updateHourlyRate(vehicleType, request.hourlyRate()));
    }

    // ---- Report ----

    /** Senza parametri: ultimi 30 giorni, oggi incluso. */
    public RevenueReportResponse getRevenueReport(LocalDate from, LocalDate to) {
        LocalDate effectiveTo = to != null ? to : LocalDate.now(clock);
        LocalDate effectiveFrom = from != null ? from : effectiveTo.minusDays(DEFAULT_REPORT_DAYS);
        return reportMapper.toRevenueReport(effectiveFrom, effectiveTo,
                reportService.revenueByVehicleType(effectiveFrom, effectiveTo));
    }
}

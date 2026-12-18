package com.example.smartparking.controller;

import com.example.smartparking.dto.report.RevenueReportResponse;
import com.example.smartparking.dto.spot.ParkingSpotRequest;
import com.example.smartparking.dto.spot.ParkingSpotResponse;
import com.example.smartparking.dto.spot.SpotStatusUpdateRequest;
import com.example.smartparking.dto.tariff.TariffRequest;
import com.example.smartparking.dto.tariff.TariffResponse;
import com.example.smartparking.entity.VehicleType;
import com.example.smartparking.facade.AdminFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Funzioni riservate a ROLE_ADMIN: posti auto, tariffe, report incassi.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminFacade adminFacade;

    @GetMapping("/spots")
    public List<ParkingSpotResponse> spots() {
        return adminFacade.getSpots();
    }

    @PostMapping("/spots")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingSpotResponse createSpot(@Valid @RequestBody ParkingSpotRequest request) {
        return adminFacade.createSpot(request);
    }

    @PatchMapping("/spots/{id}/status")
    public ParkingSpotResponse updateSpotStatus(@PathVariable Long id,
                                                @Valid @RequestBody SpotStatusUpdateRequest request) {
        return adminFacade.updateSpotStatus(id, request);
    }

    @DeleteMapping("/spots/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSpot(@PathVariable Long id) {
        adminFacade.deleteSpot(id);
    }

    @GetMapping("/tariffs")
    public List<TariffResponse> tariffs() {
        return adminFacade.getTariffs();
    }

    @PutMapping("/tariffs/{vehicleType}")
    public TariffResponse updateTariff(@PathVariable VehicleType vehicleType,
                                       @Valid @RequestBody TariffRequest request) {
        return adminFacade.updateTariff(vehicleType, request);
    }

    /** Report incassi; date ISO (yyyy-MM-dd) incluse. Default: ultimi 30 giorni. */
    @GetMapping("/reports/revenue")
    public RevenueReportResponse revenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return adminFacade.getRevenueReport(from, to);
    }
}

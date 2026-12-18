package com.example.smartparking.controller;

import com.example.smartparking.dto.parking.CapacityResponse;
import com.example.smartparking.dto.parking.CheckInRequest;
import com.example.smartparking.dto.parking.CheckOutRequest;
import com.example.smartparking.dto.parking.ParkingSessionResponse;
import com.example.smartparking.entity.SessionStatus;
import com.example.smartparking.facade.ParkingFacade;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/parking")
@RequiredArgsConstructor
public class ParkingController {

    private final ParkingFacade parkingFacade;

    /** Ingresso: un ROLE_USER registra i propri veicoli, un OPERATOR registra ingressi manuali. */
    @PostMapping("/check-in")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('USER', 'OPERATOR')")
    public ParkingSessionResponse checkIn(@Valid @RequestBody CheckInRequest request,
                                          @AuthenticationPrincipal UserDetails principal) {
        return parkingFacade.checkIn(request, principal);
    }

    /** Uscita: un ROLE_USER può chiudere solo le proprie soste. */
    @PostMapping("/check-out")
    @PreAuthorize("hasAnyRole('USER', 'OPERATOR')")
    public ParkingSessionResponse checkOut(@Valid @RequestBody CheckOutRequest request,
                                           @AuthenticationPrincipal UserDetails principal) {
        return parkingFacade.checkOut(request, principal);
    }

    /** Capienza in tempo reale. */
    @GetMapping("/capacity")
    @PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
    public CapacityResponse capacity() {
        return parkingFacade.getCapacity();
    }

    @GetMapping("/sessions/active")
    @PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
    public List<ParkingSessionResponse> activeSessions() {
        return parkingFacade.getActiveSessions();
    }

    /** Storico delle proprie soste. */
    @GetMapping("/sessions/me")
    @PreAuthorize("hasRole('USER')")
    public List<ParkingSessionResponse> mySessions(@AuthenticationPrincipal UserDetails principal) {
        return parkingFacade.getMySessions(principal);
    }

    /** Tutte le sessioni (filtro opzionale per stato). */
    @GetMapping("/sessions")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ParkingSessionResponse> allSessions(@RequestParam(required = false) SessionStatus status) {
        return parkingFacade.getAllSessions(status);
    }

    @GetMapping("/sessions/{id}")
    @PreAuthorize("isAuthenticated()")
    public ParkingSessionResponse session(@PathVariable @Positive Long id,
                                          @AuthenticationPrincipal UserDetails principal) {
        return parkingFacade.getSession(id, principal);
    }
}

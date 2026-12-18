package com.example.smartparking.facade;

import com.example.smartparking.dto.parking.CapacityResponse;
import com.example.smartparking.dto.parking.CheckInRequest;
import com.example.smartparking.dto.parking.CheckOutRequest;
import com.example.smartparking.dto.parking.ParkingSessionResponse;
import com.example.smartparking.entity.ParkingSession;
import com.example.smartparking.entity.RoleName;
import com.example.smartparking.entity.SessionStatus;
import com.example.smartparking.entity.User;
import com.example.smartparking.exception.ResourceNotFoundException;
import com.example.smartparking.mapper.ParkingSessionMapper;
import com.example.smartparking.mapper.ReportMapper;
import com.example.smartparking.service.ParkingService;
import com.example.smartparking.service.ParkingSpotService;
import com.example.smartparking.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Orchestrazione delle operazioni di parcheggio: risolve l'utente corrente, applica le regole
 * di visibilità per ruolo (un ROLE_USER vede/chiude solo le proprie soste) e restituisce DTO.
 */
@Component
@RequiredArgsConstructor
public class ParkingFacade {

    private static final Set<String> STAFF_ROLES =
            Set.of(RoleName.ROLE_ADMIN.name(), RoleName.ROLE_OPERATOR.name());

    private final ParkingService parkingService;
    private final ParkingSpotService parkingSpotService;
    private final UserService userService;
    private final ParkingSessionMapper sessionMapper;
    private final ReportMapper reportMapper;

    public ParkingSessionResponse checkIn(CheckInRequest request, UserDetails principal) {
        User user = userService.getByUsername(principal.getUsername());
        ParkingSession session = parkingService.checkIn(request.licensePlate(), request.vehicleType(), user);
        return sessionMapper.toResponse(session);
    }

    public ParkingSessionResponse checkOut(CheckOutRequest request, UserDetails principal) {
        String owner = isStaff(principal) ? null : principal.getUsername();
        return sessionMapper.toResponse(parkingService.checkOut(request.licensePlate(), owner));
    }

    /** Lo staff vede qualsiasi sosta; un ROLE_USER solo le proprie (altrimenti 404, senza rivelarne l'esistenza). */
    public ParkingSessionResponse getSession(Long id, UserDetails principal) {
        ParkingSession session = parkingService.getSession(id);
        if (!isStaff(principal)) {
            boolean owned = session.getUser() != null
                    && session.getUser().getUsername().equals(principal.getUsername());
            if (!owned) {
                throw ResourceNotFoundException.of("Sosta", id);
            }
        }
        return sessionMapper.toResponse(session);
    }

    public List<ParkingSessionResponse> getMySessions(UserDetails principal) {
        return sessionMapper.toResponseList(parkingService.getSessionsByUser(principal.getUsername()));
    }

    public List<ParkingSessionResponse> getActiveSessions() {
        return sessionMapper.toResponseList(parkingService.getActiveSessions());
    }

    public List<ParkingSessionResponse> getAllSessions(SessionStatus status) {
        return sessionMapper.toResponseList(parkingService.getAllSessions(status));
    }

    public CapacityResponse getCapacity() {
        return reportMapper.toCapacity(parkingSpotService.countByVehicleTypeAndStatus());
    }

    private static boolean isStaff(UserDetails principal) {
        return principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(STAFF_ROLES::contains);
    }
}

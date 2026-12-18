package com.example.smartparking.mapper;

import com.example.smartparking.dto.parking.ParkingSessionResponse;
import com.example.smartparking.entity.ParkingSession;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ParkingSessionMapper {

    @Mapping(target = "spotCode", source = "spot.code")
    @Mapping(target = "username", source = "user.username")
    ParkingSessionResponse toResponse(ParkingSession session);

    List<ParkingSessionResponse> toResponseList(List<ParkingSession> sessions);
}

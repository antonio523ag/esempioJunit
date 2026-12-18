package com.example.smartparking.mapper;

import com.example.smartparking.dto.spot.ParkingSpotRequest;
import com.example.smartparking.dto.spot.ParkingSpotResponse;
import com.example.smartparking.entity.ParkingSpot;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ParkingSpotMapper {

    ParkingSpotResponse toResponse(ParkingSpot spot);

    List<ParkingSpotResponse> toResponseList(List<ParkingSpot> spots);

    /** Un nuovo posto nasce sempre FREE (valore di default dell'entità). */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    ParkingSpot toEntity(ParkingSpotRequest request);
}

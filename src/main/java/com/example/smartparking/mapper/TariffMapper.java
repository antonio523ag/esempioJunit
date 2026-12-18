package com.example.smartparking.mapper;

import com.example.smartparking.dto.tariff.TariffResponse;
import com.example.smartparking.entity.Tariff;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TariffMapper {

    TariffResponse toResponse(Tariff tariff);

    List<TariffResponse> toResponseList(List<Tariff> tariffs);
}

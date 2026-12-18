package com.example.smartparking.mapper;

import com.example.smartparking.dto.parking.CapacityResponse;
import com.example.smartparking.dto.report.RevenueReportResponse;
import com.example.smartparking.entity.SpotStatus;
import com.example.smartparking.entity.VehicleType;
import com.example.smartparking.repository.projection.RevenueByVehicleType;
import com.example.smartparking.repository.projection.SpotCountView;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Mapper manuale per gli aggregati (capienza e incassi): qui servono somme e
 * riempimento delle tipologie mancanti, logica non esprimibile in modo pulito con MapStruct.
 */
@Component
public class ReportMapper {

    public CapacityResponse toCapacity(List<SpotCountView> counts) {
        Map<VehicleType, long[]> byType = new EnumMap<>(VehicleType.class);
        for (VehicleType type : VehicleType.values()) {
            byType.put(type, new long[SpotStatus.values().length]);
        }
        for (SpotCountView row : counts) {
            byType.get(row.getVehicleType())[row.getStatus().ordinal()] += row.getTotal();
        }

        List<CapacityResponse.ByVehicleType> details = new ArrayList<>();
        long free = 0;
        long occupied = 0;
        long maintenance = 0;
        for (Map.Entry<VehicleType, long[]> entry : byType.entrySet()) {
            long[] c = entry.getValue();
            long f = c[SpotStatus.FREE.ordinal()];
            long o = c[SpotStatus.OCCUPIED.ordinal()];
            long m = c[SpotStatus.MAINTENANCE.ordinal()];
            details.add(new CapacityResponse.ByVehicleType(entry.getKey(), f + o + m, f, o, m));
            free += f;
            occupied += o;
            maintenance += m;
        }
        return new CapacityResponse(free + occupied + maintenance, free, occupied, maintenance, details);
    }

    public RevenueReportResponse toRevenueReport(LocalDate from, LocalDate to, List<RevenueByVehicleType> rows) {
        List<RevenueReportResponse.ByVehicleType> details = rows.stream()
                .map(r -> new RevenueReportResponse.ByVehicleType(r.vehicleType(), r.sessions(),
                        r.revenue().setScale(2, RoundingMode.HALF_UP)))
                .toList();
        long sessions = details.stream().mapToLong(RevenueReportResponse.ByVehicleType::sessions).sum();
        BigDecimal total = details.stream()
                .map(RevenueReportResponse.ByVehicleType::revenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        return new RevenueReportResponse(from, to, sessions, total, details);
    }
}

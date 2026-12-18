package com.example.smartparking.dto.report;

import com.example.smartparking.entity.VehicleType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Report incassi delle sessioni completate con uscita nell'intervallo [from, to] (date incluse).
 */
public record RevenueReportResponse(
        LocalDate from,
        LocalDate to,
        long completedSessions,
        BigDecimal totalRevenue,
        List<ByVehicleType> byVehicleType
) {

    public record ByVehicleType(VehicleType vehicleType, long sessions, BigDecimal revenue) {
    }
}

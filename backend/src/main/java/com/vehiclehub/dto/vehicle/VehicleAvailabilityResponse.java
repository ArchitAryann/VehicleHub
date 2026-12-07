package com.vehiclehub.dto.vehicle;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VehicleAvailabilityResponse(
        Long vehicleId,
        boolean available,
        String reason,
        LocalDate pickupDate,
        LocalDate returnDate,
        int totalDays,
        BigDecimal dailyRate,
        BigDecimal baseAmount,
        BigDecimal taxAmount,
        BigDecimal rentalTotalWithTax,
        BigDecimal securityDeposit,
        BigDecimal payableNowWithDeposit
) {}

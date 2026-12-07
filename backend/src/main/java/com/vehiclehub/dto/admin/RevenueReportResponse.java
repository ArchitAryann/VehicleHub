package com.vehiclehub.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RevenueReportResponse(
        LocalDate fromDate,
        LocalDate toDate,
        long totalBookingsInPeriod,
        long confirmedOrCompletedCount,
        long cancelledCount,
        BigDecimal grossRentalAmount,
        BigDecimal totalDiscounts,
        BigDecimal totalTaxCollected,
        BigDecimal totalRefunds,
        BigDecimal netRentalRevenue,
        BigDecimal totalMaintenanceCost,
        BigDecimal estimatedNetProfit,
        List<ReportRowDTO> bookings
) {
    public record ReportRowDTO(
            String bookingReference,
            String customerName,
            String vehicleName,
            String category,
            LocalDate pickupDate,
            LocalDate returnDate,
            String status,
            BigDecimal baseAmount,
            BigDecimal discountAmount,
            BigDecimal taxAmount,
            BigDecimal finalAmount,
            BigDecimal refundAmount
    ) {}
}

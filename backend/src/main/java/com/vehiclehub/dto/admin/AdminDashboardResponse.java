package com.vehiclehub.dto.admin;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record AdminDashboardResponse(
        long totalCustomers,
        long totalVehicles,
        long availableVehicles,
        long maintenanceVehicles,
        long totalBookings,
        long activeBookings,
        long completedBookings,
        long cancelledBookings,
        long pendingPaymentBookings,
        BigDecimal totalRentalRevenue,
        List<MonthlyMetricDTO> monthlyRevenue,
        List<MonthlyBookingTrendDTO> bookingTrends,
        List<TopVehicleDTO> mostRentedVehicles,
        Map<String, Long> categoryDistribution
) {
    public record MonthlyMetricDTO(String month, BigDecimal revenue) {}

    public record MonthlyBookingTrendDTO(String month, long total, long confirmedOrCompleted, long cancelled) {}

    public record TopVehicleDTO(String vehicleName, long rentalCount) {}
}

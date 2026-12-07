package com.vehiclehub.dto.customer;

import com.vehiclehub.dto.auth.AuthUserResponse;
import com.vehiclehub.dto.booking.BookingResponse;

import java.math.BigDecimal;
import java.util.List;

public record CustomerDashboardResponse(
        AuthUserResponse profile,
        long totalBookings,
        long activeBookings,
        long completedBookings,
        long cancelledBookings,
        long pendingPaymentBookings,
        BigDecimal totalSpent,
        List<BookingResponse> recentBookings
) {}

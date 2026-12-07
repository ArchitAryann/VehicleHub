package com.vehiclehub.dto.booking;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateBookingRequest(
        @NotNull(message = "Vehicle ID is required")
        Long vehicleId,

        @NotNull(message = "Pickup location is required")
        Long pickupLocationId,

        @NotNull(message = "Return location is required")
        Long returnLocationId,

        @NotNull(message = "Pickup date is required")
        LocalDate pickupDate,

        @NotNull(message = "Return date is required")
        LocalDate returnDate,

        @Size(max = 40)
        String couponCode,

        @Size(max = 500)
        String notes
) {}

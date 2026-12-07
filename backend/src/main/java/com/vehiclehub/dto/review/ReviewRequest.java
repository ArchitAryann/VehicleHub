package com.vehiclehub.dto.review;

import jakarta.validation.constraints.*;

public record ReviewRequest(
        @NotNull(message = "Booking ID is required")
        Long bookingId,

        @NotNull(message = "Rating is required")
        @Min(value = 1, message = "Rating must be at least 1")
        @Max(value = 5, message = "Rating cannot exceed 5")
        Integer rating,

        @NotBlank(message = "Review title is required")
        @Size(max = 140)
        String title,

        @NotBlank(message = "Review comment is required")
        @Size(max = 1000)
        String comment
) {}

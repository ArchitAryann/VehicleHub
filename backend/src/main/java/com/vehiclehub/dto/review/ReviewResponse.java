package com.vehiclehub.dto.review;

import com.vehiclehub.model.Review;

import java.time.Instant;

public record ReviewResponse(
        Long id,
        Long bookingId,
        String bookingReference,
        Long customerId,
        String customerName,
        Long vehicleId,
        String vehicleName,
        Integer rating,
        String title,
        String comment,
        Instant createdAt
) {
    public static ReviewResponse from(Review r) {
        return new ReviewResponse(
                r.getId(),
                r.getBooking().getId(),
                r.getBooking().getBookingReference(),
                r.getCustomer().getId(),
                r.getCustomer().getFullName(),
                r.getVehicle().getId(),
                r.getVehicle().getBrand() + " " + r.getVehicle().getModel(),
                r.getRating(),
                r.getTitle(),
                r.getComment(),
                r.getCreatedAt()
        );
    }
}

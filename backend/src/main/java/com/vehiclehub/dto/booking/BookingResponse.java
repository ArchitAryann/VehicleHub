package com.vehiclehub.dto.booking;

import com.vehiclehub.model.Booking;
import com.vehiclehub.model.enums.BookingStatus;
import com.vehiclehub.model.enums.VehicleCategory;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record BookingResponse(
        Long id,
        String bookingReference,
        Long customerId,
        String customerName,
        String customerEmail,
        Long vehicleId,
        String vehicleBrand,
        String vehicleModel,
        String vehicleRegistrationNumber,
        VehicleCategory vehicleCategory,
        String vehicleImageUrl,
        Long pickupLocationId,
        String pickupLocationName,
        String pickupCity,
        Long returnLocationId,
        String returnLocationName,
        String returnCity,
        LocalDate pickupDate,
        LocalDate returnDate,
        Integer totalDays,
        BigDecimal dailyRateSnapshot,
        BigDecimal securityDepositSnapshot,
        BigDecimal baseAmount,
        BigDecimal discountAmount,
        BigDecimal taxAmount,
        BigDecimal finalAmount,
        BigDecimal payableWithDeposit,
        String couponCode,
        BookingStatus status,
        String cancellationReason,
        Instant cancelledAt,
        BigDecimal refundAmount,
        String notes,
        boolean hasInvoice,
        boolean hasReview,
        boolean cancellable,
        Instant createdAt
) {
    public static BookingResponse from(
            Booking b,
            String couponCode,
            boolean hasInvoice,
            boolean hasReview
    ) {
        boolean cancellable = b.getStatus() == BookingStatus.PENDING_PAYMENT
                || (b.getStatus() == BookingStatus.CONFIRMED && LocalDate.now().isBefore(b.getPickupDate()));
        return new BookingResponse(
                b.getId(),
                b.getBookingReference(),
                b.getCustomer().getId(),
                b.getCustomer().getFullName(),
                b.getCustomer().getEmail(),
                b.getVehicle().getId(),
                b.getVehicle().getBrand(),
                b.getVehicle().getModel(),
                b.getVehicle().getRegistrationNumber(),
                b.getVehicle().getCategory(),
                b.getVehicle().getPrimaryImageUrl(),
                b.getPickupLocation().getId(),
                b.getPickupLocation().getName(),
                b.getPickupLocation().getCity(),
                b.getReturnLocation().getId(),
                b.getReturnLocation().getName(),
                b.getReturnLocation().getCity(),
                b.getPickupDate(),
                b.getReturnDate(),
                b.getTotalDays(),
                b.getDailyRateSnapshot(),
                b.getSecurityDepositSnapshot(),
                b.getBaseAmount(),
                b.getDiscountAmount(),
                b.getTaxAmount(),
                b.getFinalAmount(),
                b.getFinalAmount().add(b.getSecurityDepositSnapshot()),
                couponCode,
                b.getStatus(),
                b.getCancellationReason(),
                b.getCancelledAt(),
                b.getRefundAmount(),
                b.getNotes(),
                hasInvoice,
                hasReview,
                cancellable,
                b.getCreatedAt()
        );
    }
}

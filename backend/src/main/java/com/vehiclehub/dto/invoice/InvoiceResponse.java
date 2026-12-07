package com.vehiclehub.dto.invoice;

import com.vehiclehub.model.Invoice;
import com.vehiclehub.model.enums.PaymentMethod;
import com.vehiclehub.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record InvoiceResponse(
        Long id,
        String invoiceNumber,
        Long bookingId,
        String bookingReference,
        String transactionId,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        String vehicleBrand,
        String vehicleModel,
        String vehicleRegistrationNumber,
        String pickupLocation,
        String returnLocation,
        LocalDate pickupDate,
        LocalDate returnDate,
        Integer totalDays,
        BigDecimal dailyRate,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal taxAmount,
        BigDecimal depositAmount,
        BigDecimal totalAmount,
        Instant issuedAt,
        String billingName,
        String billingEmail,
        String billingAddress
) {
    public static InvoiceResponse from(Invoice inv) {
        var b = inv.getBooking();
        var v = b.getVehicle();
        var p = inv.getPayment();
        return new InvoiceResponse(
                inv.getId(),
                inv.getInvoiceNumber(),
                b.getId(),
                b.getBookingReference(),
                p.getTransactionId(),
                p.getPaymentMethod(),
                p.getStatus(),
                v.getBrand(),
                v.getModel(),
                v.getRegistrationNumber(),
                b.getPickupLocation().getName() + ", " + b.getPickupLocation().getCity(),
                b.getReturnLocation().getName() + ", " + b.getReturnLocation().getCity(),
                b.getPickupDate(),
                b.getReturnDate(),
                b.getTotalDays(),
                b.getDailyRateSnapshot(),
                inv.getSubtotal(),
                inv.getDiscountAmount(),
                inv.getTaxAmount(),
                inv.getDepositAmount(),
                inv.getTotalAmount(),
                inv.getIssuedAt(),
                inv.getBillingName(),
                inv.getBillingEmail(),
                inv.getBillingAddress()
        );
    }
}

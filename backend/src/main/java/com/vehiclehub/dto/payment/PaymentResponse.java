package com.vehiclehub.dto.payment;

import com.vehiclehub.model.Payment;
import com.vehiclehub.model.enums.DepositStatus;
import com.vehiclehub.model.enums.PaymentMethod;
import com.vehiclehub.model.enums.PaymentStatus;
import com.vehiclehub.model.enums.RefundStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long id,
        String transactionId,
        Long bookingId,
        String bookingReference,
        Long customerId,
        String customerName,
        String vehicleName,
        PaymentMethod paymentMethod,
        String paymentReferenceMasked,
        BigDecimal rentalAmount,
        BigDecimal depositAmount,
        BigDecimal totalPaid,
        PaymentStatus status,
        DepositStatus depositStatus,
        RefundStatus refundStatus,
        BigDecimal refundAmount,
        String failureReason,
        Instant paidAt,
        Instant createdAt
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getTransactionId(),
                p.getBooking().getId(),
                p.getBooking().getBookingReference(),
                p.getCustomer().getId(),
                p.getCustomer().getFullName(),
                p.getBooking().getVehicle().getBrand() + " " + p.getBooking().getVehicle().getModel(),
                p.getPaymentMethod(),
                p.getPaymentReferenceMasked(),
                p.getRentalAmount(),
                p.getDepositAmount(),
                p.getTotalPaid(),
                p.getStatus(),
                p.getDepositStatus(),
                p.getRefundStatus(),
                p.getRefundAmount(),
                p.getFailureReason(),
                p.getPaidAt(),
                p.getCreatedAt()
        );
    }
}

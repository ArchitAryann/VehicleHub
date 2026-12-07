package com.vehiclehub.dto.payment;

import com.vehiclehub.model.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProcessPaymentRequest(
        @NotNull(message = "Booking ID is required")
        Long bookingId,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @Size(max = 80)
        String upiId,

        @Pattern(regexp = "^$|^[0-9]{4}$", message = "Only the last 4 digits of the card should be provided")
        String cardLast4,

        @Size(max = 80)
        String cardHolderName,

        @Size(max = 80)
        String bankName,

        @NotNull(message = "Simulation outcome (SUCCESS or FAILURE) is required")
        SimulationOutcome simulateOutcome,

        @Size(max = 255)
        String failureReason
) {
    public enum SimulationOutcome {
        SUCCESS,
        FAILURE
    }
}

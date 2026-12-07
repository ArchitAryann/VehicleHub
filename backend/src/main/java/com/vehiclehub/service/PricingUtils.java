package com.vehiclehub.service;

import com.vehiclehub.exception.BadRequestException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class PricingUtils {

    public static final BigDecimal TAX_RATE = new BigDecimal("0.18");

    private PricingUtils() {}

    public static void validateRentalDates(LocalDate pickupDate, LocalDate returnDate) {
        if (pickupDate == null || returnDate == null) {
            throw new BadRequestException("Pickup date and return date are required.");
        }
        if (pickupDate.isBefore(LocalDate.now())) {
            throw new BadRequestException("Pickup date cannot be in the past.");
        }
        if (returnDate.isBefore(pickupDate)) {
            throw new BadRequestException("Return date cannot be before pickup date.");
        }
        long days = ChronoUnit.DAYS.between(pickupDate, returnDate) + 1;
        if (days > 90) {
            throw new BadRequestException("Maximum rental duration per booking is 90 days.");
        }
    }

    public static int calculateTotalDays(LocalDate pickupDate, LocalDate returnDate) {
        return (int) (ChronoUnit.DAYS.between(pickupDate, returnDate) + 1);
    }

    public static BigDecimal calculateTax(BigDecimal taxableAmount) {
        if (taxableAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return taxableAmount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }
}

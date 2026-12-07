package com.vehiclehub.dto.coupon;

import com.vehiclehub.model.enums.DiscountType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CouponRequest(
        @NotBlank(message = "Coupon code is required")
        @Size(max = 40)
        String code,

        @NotBlank(message = "Description is required")
        @Size(max = 255)
        String description,

        @NotNull(message = "Discount type is required")
        DiscountType discountType,

        @NotNull(message = "Discount value is required")
        @DecimalMin(value = "0.01", message = "Discount value must be positive")
        BigDecimal discountValue,

        @DecimalMin(value = "0.00")
        BigDecimal minBookingAmount,

        @DecimalMin(value = "0.00")
        BigDecimal maxDiscountAmount,

        @NotNull(message = "Valid from date is required")
        LocalDate validFrom,

        @NotNull(message = "Valid until date is required")
        LocalDate validUntil,

        @Min(value = 1)
        Integer usageLimit,

        Boolean active
) {}

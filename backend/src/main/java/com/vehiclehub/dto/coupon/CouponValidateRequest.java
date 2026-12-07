package com.vehiclehub.dto.coupon;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CouponValidateRequest(
        @NotBlank(message = "Coupon code is required")
        String code,

        @NotNull(message = "Base booking amount is required")
        @DecimalMin("0.01")
        BigDecimal baseAmount
) {}

package com.vehiclehub.dto.coupon;

import java.math.BigDecimal;

public record CouponValidateResponse(
        boolean valid,
        String code,
        String description,
        BigDecimal discountAmount,
        BigDecimal discountedBaseAmount,
        BigDecimal taxAmount,
        BigDecimal finalRentalAmount,
        String message
) {}

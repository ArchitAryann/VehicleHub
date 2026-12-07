package com.vehiclehub.dto.coupon;

import com.vehiclehub.model.Coupon;
import com.vehiclehub.model.enums.DiscountType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record CouponResponse(
        Long id,
        String code,
        String description,
        DiscountType discountType,
        BigDecimal discountValue,
        BigDecimal minBookingAmount,
        BigDecimal maxDiscountAmount,
        LocalDate validFrom,
        LocalDate validUntil,
        Integer usageLimit,
        Integer usedCount,
        boolean active,
        Instant createdAt
) {
    public static CouponResponse from(Coupon c) {
        return new CouponResponse(
                c.getId(),
                c.getCode(),
                c.getDescription(),
                c.getDiscountType(),
                c.getDiscountValue(),
                c.getMinBookingAmount(),
                c.getMaxDiscountAmount(),
                c.getValidFrom(),
                c.getValidUntil(),
                c.getUsageLimit(),
                c.getUsedCount(),
                c.isActive(),
                c.getCreatedAt()
        );
    }
}

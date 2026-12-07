package com.vehiclehub.service;

import com.vehiclehub.dto.coupon.CouponRequest;
import com.vehiclehub.dto.coupon.CouponResponse;
import com.vehiclehub.dto.coupon.CouponValidateResponse;
import com.vehiclehub.exception.BadRequestException;
import com.vehiclehub.exception.ConflictException;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.model.Coupon;
import com.vehiclehub.model.enums.DiscountType;
import com.vehiclehub.repository.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> getActiveCoupons() {
        LocalDate today = LocalDate.now();
        return couponRepository.findByActiveTrueOrderByValidUntilAsc().stream()
                .filter(c -> !today.isBefore(c.getValidFrom()) && !today.isAfter(c.getValidUntil()))
                .filter(c -> c.getUsedCount() < c.getUsageLimit())
                .map(CouponResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> getAllCoupons() {
        return couponRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(CouponResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CouponValidateResponse previewCoupon(String code, BigDecimal baseAmount) {
        Coupon coupon = validateAndGetCoupon(code, baseAmount);
        BigDecimal discount = computeDiscount(coupon, baseAmount);
        BigDecimal discountedBase = baseAmount.subtract(discount).max(BigDecimal.ZERO);
        BigDecimal tax = PricingUtils.calculateTax(discountedBase);
        BigDecimal finalAmount = discountedBase.add(tax);

        return new CouponValidateResponse(
                true,
                coupon.getCode(),
                coupon.getDescription(),
                discount,
                discountedBase,
                tax,
                finalAmount,
                "Coupon applied! You saved " + discount
        );
    }

    public Coupon validateAndGetCoupon(String code, BigDecimal baseAmount) {
        if (code == null || code.isBlank()) {
            throw new BadRequestException("Coupon code cannot be empty.");
        }
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new BadRequestException("Invalid coupon code: " + code.trim()));
        return assertCouponApplicable(coupon, baseAmount);
    }

    /**
     * Locks the coupon row so two concurrent bookings cannot both pass the usage limit.
     */
    @Transactional
    public Coupon lockAndValidateCoupon(String code, BigDecimal baseAmount) {
        if (code == null || code.isBlank()) {
            throw new BadRequestException("Coupon code cannot be empty.");
        }
        Coupon coupon = couponRepository.findByCodeForUpdate(code.trim())
                .orElseThrow(() -> new BadRequestException("Invalid coupon code: " + code.trim()));
        return assertCouponApplicable(coupon, baseAmount);
    }

    private Coupon assertCouponApplicable(Coupon coupon, BigDecimal baseAmount) {
        if (!coupon.isActive()) {
            throw new BadRequestException("This coupon is currently inactive.");
        }
        LocalDate today = LocalDate.now();
        if (today.isBefore(coupon.getValidFrom())) {
            throw new BadRequestException("This coupon is not active yet.");
        }
        if (today.isAfter(coupon.getValidUntil())) {
            throw new BadRequestException("This coupon has expired.");
        }
        if (coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new BadRequestException("This coupon has reached its usage limit.");
        }
        if (coupon.getMinBookingAmount() != null && baseAmount.compareTo(coupon.getMinBookingAmount()) < 0) {
            throw new BadRequestException("Minimum booking rental amount of " + coupon.getMinBookingAmount() + " is required for this coupon.");
        }
        return coupon;
    }

    public BigDecimal computeDiscount(Coupon coupon, BigDecimal baseAmount) {
        BigDecimal discount;
        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = baseAmount.multiply(coupon.getDiscountValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            if (coupon.getMaxDiscountAmount() != null && coupon.getMaxDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                discount = discount.min(coupon.getMaxDiscountAmount());
            }
        } else {
            discount = coupon.getDiscountValue();
        }
        return discount.min(baseAmount).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public CouponResponse createCoupon(CouponRequest request) {
        String normalizedCode = request.code().trim().toUpperCase();
        if (couponRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new ConflictException("Coupon code already exists: " + normalizedCode);
        }
        if (request.validUntil().isBefore(request.validFrom())) {
            throw new BadRequestException("Valid until date cannot be before valid from date.");
        }

        Coupon coupon = new Coupon();
        applyRequest(coupon, request, normalizedCode);
        coupon.setUsedCount(0);
        return CouponResponse.from(couponRepository.save(coupon));
    }

    @Transactional
    public CouponResponse updateCoupon(Long id, CouponRequest request) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
        String normalizedCode = request.code().trim().toUpperCase();
        couponRepository.findByCodeIgnoreCase(normalizedCode).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ConflictException("Another coupon already uses code: " + normalizedCode);
            }
        });
        if (request.validUntil().isBefore(request.validFrom())) {
            throw new BadRequestException("Valid until date cannot be before valid from date.");
        }

        applyRequest(coupon, request, normalizedCode);
        return CouponResponse.from(couponRepository.save(coupon));
    }

    @Transactional
    public CouponResponse toggleCoupon(Long id, boolean active) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
        coupon.setActive(active);
        return CouponResponse.from(couponRepository.save(coupon));
    }

    private void applyRequest(Coupon coupon, CouponRequest request, String normalizedCode) {
        coupon.setCode(normalizedCode);
        coupon.setDescription(request.description().trim());
        coupon.setDiscountType(request.discountType());
        coupon.setDiscountValue(request.discountValue());
        coupon.setMinBookingAmount(request.minBookingAmount() != null ? request.minBookingAmount() : BigDecimal.ZERO);
        coupon.setMaxDiscountAmount(request.maxDiscountAmount());
        coupon.setValidFrom(request.validFrom());
        coupon.setValidUntil(request.validUntil());
        coupon.setUsageLimit(request.usageLimit() != null ? request.usageLimit() : 100);
        if (request.active() != null) {
            coupon.setActive(request.active());
        }
    }
}

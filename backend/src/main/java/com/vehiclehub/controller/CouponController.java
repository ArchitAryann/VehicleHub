package com.vehiclehub.controller;

import com.vehiclehub.dto.coupon.CouponResponse;
import com.vehiclehub.dto.coupon.CouponValidateRequest;
import com.vehiclehub.dto.coupon.CouponValidateResponse;
import com.vehiclehub.service.CouponService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping("/active")
    public ResponseEntity<List<CouponResponse>> getActiveCoupons() {
        return ResponseEntity.ok(couponService.getActiveCoupons());
    }

    @PostMapping("/validate")
    public ResponseEntity<CouponValidateResponse> validateCoupon(@Valid @RequestBody CouponValidateRequest request) {
        return ResponseEntity.ok(couponService.previewCoupon(request.code(), request.baseAmount()));
    }
}

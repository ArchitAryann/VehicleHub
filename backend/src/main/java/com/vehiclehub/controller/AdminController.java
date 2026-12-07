package com.vehiclehub.controller;

import com.vehiclehub.config.SecurityUtils;
import com.vehiclehub.dto.admin.AdminDashboardResponse;
import com.vehiclehub.dto.auth.AuthUserResponse;
import com.vehiclehub.dto.booking.BookingResponse;
import com.vehiclehub.dto.booking.CancelBookingRequest;
import com.vehiclehub.dto.common.MessageResponse;
import com.vehiclehub.dto.coupon.CouponRequest;
import com.vehiclehub.dto.coupon.CouponResponse;
import com.vehiclehub.dto.location.LocationRequest;
import com.vehiclehub.dto.location.LocationResponse;
import com.vehiclehub.dto.payment.PaymentResponse;
import com.vehiclehub.dto.payment.UpdateDepositRequest;
import com.vehiclehub.dto.review.ReviewResponse;
import com.vehiclehub.dto.vehicle.VehicleRequest;
import com.vehiclehub.dto.vehicle.VehicleResponse;
import com.vehiclehub.model.enums.VehicleStatus;
import com.vehiclehub.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final VehicleService vehicleService;
    private final LocationService locationService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final CouponService couponService;
    private final ReviewService reviewService;

    public AdminController(
            AdminService adminService,
            VehicleService vehicleService,
            LocationService locationService,
            BookingService bookingService,
            PaymentService paymentService,
            CouponService couponService,
            ReviewService reviewService
    ) {
        this.adminService = adminService;
        this.vehicleService = vehicleService;
        this.locationService = locationService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.couponService = couponService;
        this.reviewService = reviewService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    // --- Vehicles ---
    @GetMapping("/vehicles")
    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {
        return ResponseEntity.ok(vehicleService.searchVehicles(null, null, null, null, null, null, null, null, true));
    }

    @PostMapping("/vehicles")
    public ResponseEntity<VehicleResponse> createVehicle(@Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleService.createVehicle(request));
    }

    @PutMapping("/vehicles/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.ok(vehicleService.updateVehicle(id, request));
    }

    @PatchMapping("/vehicles/{id}/status")
    public ResponseEntity<VehicleResponse> updateVehicleStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        VehicleStatus status = VehicleStatus.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(vehicleService.updateVehicleStatus(id, status));
    }

    @DeleteMapping("/vehicles/{id}")
    public ResponseEntity<VehicleResponse> deactivateVehicle(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.deactivateVehicle(id));
    }

    // --- Locations ---
    @GetMapping("/locations")
    public ResponseEntity<List<LocationResponse>> getAllLocations() {
        return ResponseEntity.ok(locationService.getAllLocations());
    }

    @PostMapping("/locations")
    public ResponseEntity<LocationResponse> createLocation(@Valid @RequestBody LocationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(locationService.createLocation(request));
    }

    @PutMapping("/locations/{id}")
    public ResponseEntity<LocationResponse> updateLocation(@PathVariable Long id, @Valid @RequestBody LocationRequest request) {
        return ResponseEntity.ok(locationService.updateLocation(id, request));
    }

    // --- Customers ---
    @GetMapping("/customers")
    public ResponseEntity<List<AuthUserResponse>> getAllCustomers() {
        return ResponseEntity.ok(adminService.getAllCustomers());
    }

    @PatchMapping("/customers/{id}/status")
    public ResponseEntity<AuthUserResponse> updateCustomerStatus(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        return ResponseEntity.ok(adminService.updateCustomerActiveStatus(id, active));
    }

    // --- Bookings ---
    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @PostMapping("/bookings/{id}/complete")
    public ResponseEntity<BookingResponse> completeBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.completeBooking(id));
    }

    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long id,
            @RequestBody(required = false) CancelBookingRequest request
    ) {
        String reason = request != null ? request.reason() : "Cancelled by administrator";
        return ResponseEntity.ok(bookingService.cancelBooking(id, SecurityUtils.getCurrentUserId(), true, reason));
    }

    // --- Payments ---
    @GetMapping("/payments")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @PatchMapping("/payments/{id}/deposit")
    public ResponseEntity<PaymentResponse> updateDepositStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDepositRequest request
    ) {
        return ResponseEntity.ok(paymentService.updateDepositStatus(id, request.depositStatus()));
    }

    // --- Coupons ---
    @GetMapping("/coupons")
    public ResponseEntity<List<CouponResponse>> getAllCoupons() {
        return ResponseEntity.ok(couponService.getAllCoupons());
    }

    @PostMapping("/coupons")
    public ResponseEntity<CouponResponse> createCoupon(@Valid @RequestBody CouponRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(couponService.createCoupon(request));
    }

    @PutMapping("/coupons/{id}")
    public ResponseEntity<CouponResponse> updateCoupon(@PathVariable Long id, @Valid @RequestBody CouponRequest request) {
        return ResponseEntity.ok(couponService.updateCoupon(id, request));
    }

    @PatchMapping("/coupons/{id}/toggle")
    public ResponseEntity<CouponResponse> toggleCoupon(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        return ResponseEntity.ok(couponService.toggleCoupon(id, active));
    }

    // --- Reviews ---
    @GetMapping("/reviews")
    public ResponseEntity<List<ReviewResponse>> getAllReviews() {
        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<MessageResponse> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResponseEntity.ok(new MessageResponse("Review deleted."));
    }
}

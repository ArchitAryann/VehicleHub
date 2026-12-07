package com.vehiclehub.controller;

import com.vehiclehub.config.CustomUserDetails;
import com.vehiclehub.config.SecurityUtils;
import com.vehiclehub.dto.booking.BookingResponse;
import com.vehiclehub.dto.booking.CancelBookingRequest;
import com.vehiclehub.dto.booking.CreateBookingRequest;
import com.vehiclehub.model.enums.Role;
import com.vehiclehub.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody CreateBookingRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(userId, request));
    }

    @GetMapping("/my")
    public ResponseEntity<List<BookingResponse>> getMyBookings() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.ok(bookingService.getMyBookings(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBooking(@PathVariable Long id) {
        CustomUserDetails details = SecurityUtils.getCurrentUserDetails();
        boolean isAdmin = details.getRole() == Role.ADMIN;
        return ResponseEntity.ok(bookingService.getBookingById(id, details.getId(), isAdmin));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) CancelBookingRequest request
    ) {
        CustomUserDetails details = SecurityUtils.getCurrentUserDetails();
        boolean isAdmin = details.getRole() == Role.ADMIN;
        String reason = request != null ? request.reason() : null;
        return ResponseEntity.ok(bookingService.cancelBooking(id, details.getId(), isAdmin, reason));
    }
}

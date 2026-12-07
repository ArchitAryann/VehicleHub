package com.vehiclehub.service;

import com.vehiclehub.dto.auth.AuthUserResponse;
import com.vehiclehub.dto.booking.BookingResponse;
import com.vehiclehub.dto.customer.ChangePasswordRequest;
import com.vehiclehub.dto.customer.CustomerDashboardResponse;
import com.vehiclehub.dto.customer.UpdateProfileRequest;
import com.vehiclehub.exception.BadRequestException;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.model.Booking;
import com.vehiclehub.model.Payment;
import com.vehiclehub.model.User;
import com.vehiclehub.model.enums.BookingStatus;
import com.vehiclehub.model.enums.PaymentStatus;
import com.vehiclehub.repository.BookingRepository;
import com.vehiclehub.repository.PaymentRepository;
import com.vehiclehub.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CustomerService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final BookingService bookingService;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(
            UserRepository userRepository,
            BookingRepository bookingRepository,
            PaymentRepository paymentRepository,
            BookingService bookingService,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.bookingService = bookingService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public AuthUserResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return AuthUserResponse.from(user);
    }

    @Transactional
    public AuthUserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone().trim());
        user.setDriverLicenseNumber(request.driverLicenseNumber() != null ? request.driverLicenseNumber().trim() : null);
        user.setAddress(request.address() != null ? request.address().trim() : null);
        return AuthUserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public CustomerDashboardResponse getDashboard(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        List<Booking> bookings = bookingRepository.findByCustomerIdDetailed(userId);
        List<Payment> payments = paymentRepository.findByCustomerIdDetailed(userId);

        long active = bookings.stream().filter(b -> b.getStatus() == BookingStatus.CONFIRMED).count();
        long completed = bookings.stream().filter(b -> b.getStatus() == BookingStatus.COMPLETED).count();
        long cancelled = bookings.stream().filter(b -> b.getStatus() == BookingStatus.CANCELLED).count();
        long pending = bookings.stream().filter(b -> b.getStatus() == BookingStatus.PENDING_PAYMENT).count();

        BigDecimal totalSpent = payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.SUCCESS
                        || p.getStatus() == PaymentStatus.PARTIAL_REFUND
                        || p.getStatus() == PaymentStatus.REFUNDED)
                .map(p -> p.getRentalAmount().subtract(p.getRefundAmount()).max(BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<BookingResponse> recent = bookings.stream()
                .limit(5)
                .map(bookingService::toResponse)
                .toList();

        return new CustomerDashboardResponse(
                AuthUserResponse.from(user),
                bookings.size(),
                active,
                completed,
                cancelled,
                pending,
                totalSpent,
                recent
        );
    }
}

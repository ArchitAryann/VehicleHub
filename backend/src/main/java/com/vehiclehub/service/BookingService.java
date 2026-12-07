package com.vehiclehub.service;

import com.vehiclehub.dto.booking.BookingResponse;
import com.vehiclehub.dto.booking.CreateBookingRequest;
import com.vehiclehub.exception.BadRequestException;
import com.vehiclehub.exception.ConflictException;
import com.vehiclehub.exception.ForbiddenException;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.model.*;
import com.vehiclehub.model.enums.*;
import com.vehiclehub.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final CouponRepository couponRepository;
    private final BookingCouponRepository bookingCouponRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final ReviewRepository reviewRepository;
    private final CouponService couponService;
    private final NotificationService notificationService;

    public BookingService(
            BookingRepository bookingRepository,
            VehicleRepository vehicleRepository,
            UserRepository userRepository,
            LocationRepository locationRepository,
            MaintenanceRepository maintenanceRepository,
            CouponRepository couponRepository,
            BookingCouponRepository bookingCouponRepository,
            PaymentRepository paymentRepository,
            InvoiceRepository invoiceRepository,
            ReviewRepository reviewRepository,
            CouponService couponService,
            NotificationService notificationService
    ) {
        this.bookingRepository = bookingRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.couponRepository = couponRepository;
        this.bookingCouponRepository = bookingCouponRepository;
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.reviewRepository = reviewRepository;
        this.couponService = couponService;
        this.notificationService = notificationService;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponse createBooking(Long customerId, CreateBookingRequest request) {
        PricingUtils.validateRentalDates(request.pickupDate(), request.returnDate());

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer account not found."));
        if (!customer.isActive()) {
            throw new ForbiddenException("Deactivated accounts cannot create bookings.");
        }

        // Acquire pessimistic write lock on the vehicle row to prevent concurrent double-booking
        Vehicle vehicle = vehicleRepository.findByIdForUpdate(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + request.vehicleId()));

        if (vehicle.getStatus() == VehicleStatus.INACTIVE) {
            throw new BadRequestException("This vehicle is currently inactive and cannot be booked.");
        }
        if (vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            throw new ConflictException("This vehicle is currently under maintenance and cannot be booked.");
        }
        if (maintenanceRepository.existsOverlappingMaintenance(vehicle.getId(), request.pickupDate(), request.returnDate())) {
            throw new ConflictException("Vehicle is scheduled for maintenance during the selected dates.");
        }
        if (bookingRepository.existsOverlappingActiveBooking(vehicle.getId(), request.pickupDate(), request.returnDate())) {
            throw new ConflictException("Vehicle is already booked for the selected date range. Please pick different dates.");
        }

        Location pickupLocation = locationRepository.findById(request.pickupLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Pickup location not found."));
        Location returnLocation = locationRepository.findById(request.returnLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Return location not found."));

        int totalDays = PricingUtils.calculateTotalDays(request.pickupDate(), request.returnDate());
        BigDecimal dailyRate = vehicle.getPricePerDay();
        BigDecimal deposit = vehicle.getSecurityDeposit();
        BigDecimal baseAmount = dailyRate.multiply(BigDecimal.valueOf(totalDays)).setScale(2, RoundingMode.HALF_UP);

        BigDecimal discountAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        Coupon appliedCoupon = null;
        if (request.couponCode() != null && !request.couponCode().isBlank()) {
            appliedCoupon = couponService.lockAndValidateCoupon(request.couponCode(), baseAmount);
            discountAmount = couponService.computeDiscount(appliedCoupon, baseAmount);
        }

        BigDecimal taxableAmount = baseAmount.subtract(discountAmount).max(BigDecimal.ZERO);
        BigDecimal taxAmount = PricingUtils.calculateTax(taxableAmount);
        BigDecimal finalAmount = taxableAmount.add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        Booking booking = new Booking();
        booking.setBookingReference(generateBookingReference());
        booking.setCustomer(customer);
        booking.setVehicle(vehicle);
        booking.setPickupLocation(pickupLocation);
        booking.setReturnLocation(returnLocation);
        booking.setPickupDate(request.pickupDate());
        booking.setReturnDate(request.returnDate());
        booking.setTotalDays(totalDays);
        booking.setDailyRateSnapshot(dailyRate);
        booking.setSecurityDepositSnapshot(deposit);
        booking.setBaseAmount(baseAmount);
        booking.setDiscountAmount(discountAmount);
        booking.setTaxAmount(taxAmount);
        booking.setFinalAmount(finalAmount);
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
        booking.setRefundAmount(BigDecimal.ZERO);
        booking.setNotes(request.notes() != null ? request.notes().trim() : null);

        Booking saved = bookingRepository.save(booking);

        if (appliedCoupon != null) {
            appliedCoupon.setUsedCount(appliedCoupon.getUsedCount() + 1);
            couponRepository.save(appliedCoupon);

            BookingCoupon bc = new BookingCoupon();
            bc.setBooking(saved);
            bc.setCoupon(appliedCoupon);
            bc.setCouponCodeSnapshot(appliedCoupon.getCode());
            bc.setDiscountApplied(discountAmount);
            bookingCouponRepository.save(bc);
        }

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(Long customerId) {
        return bookingRepository.findByCustomerIdDetailed(customerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAllDetailed().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long bookingId, Long requesterId, boolean isAdmin) {
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));
        if (!isAdmin && !booking.getCustomer().getId().equals(requesterId)) {
            throw new ForbiddenException("You do not have permission to view this booking.");
        }
        return toResponse(booking);
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId, Long requesterId, boolean isAdmin, String reason) {
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (!isAdmin && !booking.getCustomer().getId().equals(requesterId)) {
            throw new ForbiddenException("You do not have permission to cancel this booking.");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking is already cancelled.");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BadRequestException("Completed bookings cannot be cancelled.");
        }

        LocalDate today = LocalDate.now();
        if (!isAdmin && booking.getStatus() == BookingStatus.CONFIRMED && !today.isBefore(booking.getPickupDate())) {
            throw new BadRequestException("Confirmed bookings cannot be cancelled by customer on or after the pickup date.");
        }

        BigDecimal totalRefund = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            long daysBeforePickup = ChronoUnit.DAYS.between(today, booking.getPickupDate());
            Payment successfulPayment = paymentRepository
                    .findTopByBookingIdAndStatusOrderByCreatedAtDesc(booking.getId(), PaymentStatus.SUCCESS)
                    .orElse(null);

            if (successfulPayment != null) {
                BigDecimal rentalRefund;
                if (isAdmin || daysBeforePickup >= 2) {
                    // >= 48 hours before pickup (or admin override): 100% rental refund
                    rentalRefund = successfulPayment.getRentalAmount();
                    successfulPayment.setStatus(PaymentStatus.REFUNDED);
                } else {
                    // < 48 hours before pickup: 20% cancellation fee on rental (80% rental refund)
                    rentalRefund = successfulPayment.getRentalAmount()
                            .multiply(new BigDecimal("0.80"))
                            .setScale(2, RoundingMode.HALF_UP);
                    successfulPayment.setStatus(PaymentStatus.PARTIAL_REFUND);
                }
                // Full security deposit is always released on pre-pickup cancellation
                totalRefund = rentalRefund.add(successfulPayment.getDepositAmount()).setScale(2, RoundingMode.HALF_UP);
                successfulPayment.setDepositStatus(DepositStatus.RELEASED);
                successfulPayment.setRefundStatus(RefundStatus.PROCESSED);
                successfulPayment.setRefundAmount(totalRefund);
                paymentRepository.save(successfulPayment);
            }
        }

        // Restore coupon usage count if a coupon was attached
        bookingCouponRepository.findByBookingId(booking.getId()).ifPresent(bc -> {
            Coupon c = bc.getCoupon();
            if (c.getUsedCount() > 0) {
                c.setUsedCount(c.getUsedCount() - 1);
                couponRepository.save(c);
            }
        });

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(Instant.now());
        booking.setRefundAmount(totalRefund);
        booking.setCancellationReason(
                reason != null && !reason.isBlank() ? reason.trim() : "Cancelled by " + (isAdmin ? "admin" : "customer")
        );

        Booking saved = bookingRepository.save(booking);
        notificationService.sendCancellation(saved, totalRefund);
        return toResponse(saved);
    }

    @Transactional
    public BookingResponse completeBooking(Long bookingId) {
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Only confirmed bookings can be marked as completed.");
        }
        booking.setStatus(BookingStatus.COMPLETED);

        paymentRepository.findTopByBookingIdAndStatusOrderByCreatedAtDesc(booking.getId(), PaymentStatus.SUCCESS)
                .ifPresent(payment -> {
                    if (payment.getDepositStatus() == DepositStatus.HELD) {
                        payment.setDepositStatus(DepositStatus.RELEASED);
                        paymentRepository.save(payment);
                    }
                });

        return toResponse(bookingRepository.save(booking));
    }

    private String generateBookingReference() {
        return "VH-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public BookingResponse toResponse(Booking b) {
        String couponCode = bookingCouponRepository.findByBookingId(b.getId())
                .map(BookingCoupon::getCouponCodeSnapshot)
                .orElse(null);
        boolean hasInvoice = invoiceRepository.findDetailedByBookingId(b.getId()).isPresent();
        boolean hasReview = reviewRepository.existsByBookingId(b.getId());
        return BookingResponse.from(b, couponCode, hasInvoice, hasReview);
    }
}

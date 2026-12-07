package com.vehiclehub.repository;

import com.vehiclehub.model.BookingCoupon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingCouponRepository extends JpaRepository<BookingCoupon, Long> {
    Optional<BookingCoupon> findByBookingId(Long bookingId);
}

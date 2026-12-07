package com.vehiclehub.repository;

import com.vehiclehub.model.Payment;
import com.vehiclehub.model.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByTransactionId(String transactionId);

    Optional<Payment> findTopByBookingIdOrderByCreatedAtDesc(Long bookingId);

    Optional<Payment> findTopByBookingIdAndStatusOrderByCreatedAtDesc(Long bookingId, PaymentStatus status);

    @Query("""
        SELECT p FROM Payment p
        JOIN FETCH p.booking b
        JOIN FETCH b.vehicle v
        JOIN FETCH p.customer c
        WHERE p.customer.id = :customerId
        ORDER BY p.createdAt DESC
        """)
    List<Payment> findByCustomerIdDetailed(@Param("customerId") Long customerId);

    @Query("""
        SELECT p FROM Payment p
        JOIN FETCH p.booking b
        JOIN FETCH b.vehicle v
        JOIN FETCH p.customer c
        ORDER BY p.createdAt DESC
        """)
    List<Payment> findAllDetailed();

    @Query("""
        SELECT COALESCE(SUM(
            p.rentalAmount - LEAST(p.rentalAmount, GREATEST(p.refundAmount - p.depositAmount, 0))
        ), 0)
        FROM Payment p
        WHERE p.status IN (com.vehiclehub.model.enums.PaymentStatus.SUCCESS,
                           com.vehiclehub.model.enums.PaymentStatus.PARTIAL_REFUND,
                           com.vehiclehub.model.enums.PaymentStatus.REFUNDED)
        """)
    BigDecimal calculateNetRentalRevenue();
}

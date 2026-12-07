package com.vehiclehub.repository;

import com.vehiclehub.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    @Query("""
        SELECT i FROM Invoice i
        JOIN FETCH i.booking b
        JOIN FETCH b.vehicle v
        JOIN FETCH b.pickupLocation pl
        JOIN FETCH b.returnLocation rl
        JOIN FETCH i.payment p
        WHERE b.id = :bookingId
        """)
    Optional<Invoice> findDetailedByBookingId(@Param("bookingId") Long bookingId);
}

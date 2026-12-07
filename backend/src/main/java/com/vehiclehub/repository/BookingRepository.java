package com.vehiclehub.repository;

import com.vehiclehub.model.Booking;
import com.vehiclehub.model.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingReference(String bookingReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);

    @Query("""
        SELECT b FROM Booking b
        JOIN FETCH b.vehicle v
        JOIN FETCH b.customer c
        JOIN FETCH b.pickupLocation pl
        JOIN FETCH b.returnLocation rl
        WHERE b.id = :id
        """)
    Optional<Booking> findDetailedById(@Param("id") Long id);

    @Query("""
        SELECT b FROM Booking b
        JOIN FETCH b.vehicle v
        JOIN FETCH b.pickupLocation pl
        JOIN FETCH b.returnLocation rl
        WHERE b.customer.id = :customerId
        ORDER BY b.createdAt DESC
        """)
    List<Booking> findByCustomerIdDetailed(@Param("customerId") Long customerId);

    @Query("""
        SELECT b FROM Booking b
        JOIN FETCH b.vehicle v
        JOIN FETCH b.customer c
        JOIN FETCH b.pickupLocation pl
        JOIN FETCH b.returnLocation rl
        ORDER BY b.createdAt DESC
        """)
    List<Booking> findAllDetailed();

    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.vehicle.id = :vehicleId
          AND b.status IN (com.vehiclehub.model.enums.BookingStatus.PENDING_PAYMENT,
                           com.vehiclehub.model.enums.BookingStatus.CONFIRMED)
          AND b.pickupDate <= :returnDate
          AND b.returnDate >= :pickupDate
        """)
    boolean existsOverlappingActiveBooking(
            @Param("vehicleId") Long vehicleId,
            @Param("pickupDate") LocalDate pickupDate,
            @Param("returnDate") LocalDate returnDate
    );

    @Query("""
        SELECT b FROM Booking b
        WHERE b.vehicle.id = :vehicleId
          AND b.status IN (com.vehiclehub.model.enums.BookingStatus.PENDING_PAYMENT,
                           com.vehiclehub.model.enums.BookingStatus.CONFIRMED)
          AND b.returnDate >= :fromDate
        ORDER BY b.pickupDate ASC
        """)
    List<Booking> findUpcomingBlockedBookingsForVehicle(
            @Param("vehicleId") Long vehicleId,
            @Param("fromDate") LocalDate fromDate
    );

    @Query("""
        SELECT b FROM Booking b
        JOIN FETCH b.customer c
        JOIN FETCH b.vehicle v
        JOIN FETCH b.pickupLocation pl
        WHERE b.status = com.vehiclehub.model.enums.BookingStatus.CONFIRMED
          AND b.pickupDate = :pickupDate
        ORDER BY b.id
        """)
    List<Booking> findConfirmedBookingsForPickupOn(@Param("pickupDate") LocalDate pickupDate);

    long countByStatus(BookingStatus status);

    @Query("""
        SELECT CONCAT(v.brand, ' ', v.model), COUNT(b)
        FROM Booking b
        JOIN b.vehicle v
        WHERE b.status IN (com.vehiclehub.model.enums.BookingStatus.CONFIRMED,
                           com.vehiclehub.model.enums.BookingStatus.COMPLETED)
        GROUP BY v.id, v.brand, v.model
        ORDER BY COUNT(b) DESC
        """)
    List<Object[]> findMostRentedVehicles();
}

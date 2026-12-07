package com.vehiclehub.repository;

import com.vehiclehub.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByBookingId(Long bookingId);

    Optional<Review> findByBookingId(Long bookingId);

    @Query("""
        SELECT r FROM Review r
        JOIN FETCH r.customer c
        JOIN FETCH r.vehicle v
        WHERE v.id = :vehicleId
        ORDER BY r.createdAt DESC
        """)
    List<Review> findByVehicleIdDetailed(@Param("vehicleId") Long vehicleId);

    @Query("""
        SELECT r FROM Review r
        JOIN FETCH r.customer c
        JOIN FETCH r.vehicle v
        WHERE c.id = :customerId
        ORDER BY r.createdAt DESC
        """)
    List<Review> findByCustomerIdDetailed(@Param("customerId") Long customerId);

    @Query("""
        SELECT r FROM Review r
        JOIN FETCH r.customer c
        JOIN FETCH r.vehicle v
        ORDER BY r.createdAt DESC
        """)
    List<Review> findAllDetailed();

    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM Review r WHERE r.vehicle.id = :vehicleId")
    Double findAverageRatingByVehicleId(@Param("vehicleId") Long vehicleId);

    long countByVehicleId(Long vehicleId);
}

package com.vehiclehub.repository;

import com.vehiclehub.model.Inspection;
import com.vehiclehub.model.enums.InspectionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InspectionRepository extends JpaRepository<Inspection, Long> {

    Optional<Inspection> findByBookingIdAndInspectionType(Long bookingId, InspectionType inspectionType);

    @Query("""
        SELECT i FROM Inspection i
        JOIN FETCH i.booking b
        JOIN FETCH i.vehicle v
        JOIN FETCH i.inspector u
        WHERE b.id = :bookingId
        ORDER BY i.inspectedAt ASC
        """)
    List<Inspection> findByBookingIdDetailed(@Param("bookingId") Long bookingId);

    @Query("""
        SELECT i FROM Inspection i
        JOIN FETCH i.booking b
        JOIN FETCH i.vehicle v
        JOIN FETCH i.inspector u
        ORDER BY i.inspectedAt DESC
        """)
    List<Inspection> findAllDetailed();
}

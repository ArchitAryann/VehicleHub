package com.vehiclehub.repository;

import com.vehiclehub.model.Maintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {

    @Query("""
        SELECT m FROM Maintenance m
        JOIN FETCH m.vehicle v
        JOIN FETCH m.createdBy u
        ORDER BY m.startDate DESC, m.id DESC
        """)
    List<Maintenance> findAllDetailed();

    List<Maintenance> findByVehicleIdOrderByStartDateDesc(Long vehicleId);

    @Query("""
        SELECT COUNT(m) > 0 FROM Maintenance m
        WHERE m.vehicle.id = :vehicleId
          AND m.status IN (com.vehiclehub.model.enums.MaintenanceStatus.SCHEDULED,
                           com.vehiclehub.model.enums.MaintenanceStatus.IN_PROGRESS)
          AND m.startDate <= :returnDate
          AND m.endDate >= :pickupDate
        """)
    boolean existsOverlappingMaintenance(
            @Param("vehicleId") Long vehicleId,
            @Param("pickupDate") LocalDate pickupDate,
            @Param("returnDate") LocalDate returnDate
    );
}

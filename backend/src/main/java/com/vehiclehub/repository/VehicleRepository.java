package com.vehiclehub.repository;

import com.vehiclehub.model.Vehicle;
import com.vehiclehub.model.enums.VehicleCategory;
import com.vehiclehub.model.enums.VehicleStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    Optional<Vehicle> findByRegistrationNumberIgnoreCase(String registrationNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vehicle v WHERE v.id = :id")
    Optional<Vehicle> findByIdForUpdate(@Param("id") Long id);

    @Query("""
        SELECT v FROM Vehicle v
        JOIN FETCH v.location l
        WHERE (:includeInactive = true OR v.status <> com.vehiclehub.model.enums.VehicleStatus.INACTIVE)
          AND (:category IS NULL OR v.category = :category)
          AND (:status IS NULL OR v.status = :status)
          AND (:locationId IS NULL OR l.id = :locationId)
          AND (:minPrice IS NULL OR v.pricePerDay >= :minPrice)
          AND (:maxPrice IS NULL OR v.pricePerDay <= :maxPrice)
          AND (:keyword IS NULL OR :keyword = '' OR
               LOWER(v.brand) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(v.model) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(l.city) LIKE LOWER(CONCAT('%', :keyword, '%')))
        ORDER BY v.id DESC
        """)
    List<Vehicle> searchVehicles(
            @Param("category") VehicleCategory category,
            @Param("status") VehicleStatus status,
            @Param("locationId") Long locationId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("keyword") String keyword,
            @Param("includeInactive") boolean includeInactive
    );

    long countByStatus(VehicleStatus status);

    @Query("SELECT v.category, COUNT(v) FROM Vehicle v WHERE v.status <> com.vehiclehub.model.enums.VehicleStatus.INACTIVE GROUP BY v.category")
    List<Object[]> countActiveVehiclesByCategory();
}

package com.vehiclehub.repository;

import com.vehiclehub.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Long> {
    List<Location> findByActiveTrueOrderByCityAscNameAsc();
    List<Location> findAllByOrderByCityAscNameAsc();
}

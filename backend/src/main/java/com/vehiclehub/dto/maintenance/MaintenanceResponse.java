package com.vehiclehub.dto.maintenance;

import com.vehiclehub.model.Maintenance;
import com.vehiclehub.model.enums.MaintenanceStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record MaintenanceResponse(
        Long id,
        Long vehicleId,
        String vehicleName,
        String registrationNumber,
        String maintenanceType,
        String description,
        String serviceCenter,
        BigDecimal cost,
        LocalDate startDate,
        LocalDate endDate,
        MaintenanceStatus status,
        String createdByName,
        Instant createdAt
) {
    public static MaintenanceResponse from(Maintenance m) {
        return new MaintenanceResponse(
                m.getId(),
                m.getVehicle().getId(),
                m.getVehicle().getBrand() + " " + m.getVehicle().getModel(),
                m.getVehicle().getRegistrationNumber(),
                m.getMaintenanceType(),
                m.getDescription(),
                m.getServiceCenter(),
                m.getCost(),
                m.getStartDate(),
                m.getEndDate(),
                m.getStatus(),
                m.getCreatedBy().getFullName(),
                m.getCreatedAt()
        );
    }
}

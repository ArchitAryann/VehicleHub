package com.vehiclehub.dto.maintenance;

import com.vehiclehub.model.enums.MaintenanceStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceRequest(
        @NotNull(message = "Vehicle ID is required")
        Long vehicleId,

        @NotBlank(message = "Maintenance type is required")
        @Size(max = 100)
        String maintenanceType,

        @NotBlank(message = "Description is required")
        @Size(max = 500)
        String description,

        @NotBlank(message = "Service center is required")
        @Size(max = 150)
        String serviceCenter,

        @NotNull(message = "Cost is required")
        @DecimalMin("0.00")
        BigDecimal cost,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate,

        MaintenanceStatus status
) {}

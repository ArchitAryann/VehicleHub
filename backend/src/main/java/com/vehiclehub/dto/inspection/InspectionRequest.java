package com.vehiclehub.dto.inspection;

import com.vehiclehub.model.enums.InspectionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record InspectionRequest(
        @NotNull(message = "Booking ID is required")
        Long bookingId,

        @NotNull(message = "Inspection type is required")
        InspectionType inspectionType,

        @NotBlank(message = "Fuel level is required")
        @Size(max = 40)
        String fuelLevel,

        @NotNull(message = "Odometer reading is required")
        @Min(0)
        Integer odometerReading,

        @NotBlank(message = "Exterior condition is required")
        @Size(max = 255)
        String exteriorCondition,

        @NotBlank(message = "Interior condition is required")
        @Size(max = 255)
        String interiorCondition,

        @Size(max = 500)
        String damageNotes,

        @DecimalMin("0.00")
        BigDecimal extraCharges
) {}

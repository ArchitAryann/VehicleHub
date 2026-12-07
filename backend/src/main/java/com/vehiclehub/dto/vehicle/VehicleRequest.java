package com.vehiclehub.dto.vehicle;

import com.vehiclehub.model.enums.FuelType;
import com.vehiclehub.model.enums.TransmissionType;
import com.vehiclehub.model.enums.VehicleCategory;
import com.vehiclehub.model.enums.VehicleStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record VehicleRequest(
        @NotBlank(message = "Brand is required")
        @Size(max = 80)
        String brand,

        @NotBlank(message = "Model is required")
        @Size(max = 100)
        String model,

        @NotBlank(message = "Registration number is required")
        @Size(max = 40)
        String registrationNumber,

        @NotNull(message = "Category is required")
        VehicleCategory category,

        @NotNull(message = "Fuel type is required")
        FuelType fuelType,

        @NotNull(message = "Transmission is required")
        TransmissionType transmission,

        @NotNull(message = "Seating capacity is required")
        @Min(value = 1, message = "Seating capacity must be at least 1")
        @Max(value = 20, message = "Seating capacity must not exceed 20")
        Integer seatingCapacity,

        @NotBlank(message = "Mileage is required")
        @Size(max = 50)
        String mileage,

        @NotNull(message = "Price per day is required")
        @DecimalMin(value = "1.00", message = "Price per day must be positive")
        BigDecimal pricePerDay,

        @NotNull(message = "Security deposit is required")
        @DecimalMin(value = "0.00", message = "Security deposit cannot be negative")
        BigDecimal securityDeposit,

        @NotNull(message = "Location is required")
        Long locationId,

        String description,

        @Size(max = 500)
        String primaryImageUrl,

        List<String> additionalImageUrls,

        VehicleStatus status
) {}

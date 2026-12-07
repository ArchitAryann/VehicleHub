package com.vehiclehub.dto.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 120)
        String fullName,

        @NotBlank(message = "Phone number is required")
        @Size(min = 7, max = 25)
        String phone,

        @Size(max = 60)
        String driverLicenseNumber,

        @Size(max = 255)
        String address
) {}

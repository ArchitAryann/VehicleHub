package com.vehiclehub.dto.location;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LocationRequest(
        @NotBlank(message = "Location name is required")
        @Size(max = 120)
        String name,

        @NotBlank(message = "City is required")
        @Size(max = 80)
        String city,

        @NotBlank(message = "Address is required")
        @Size(max = 255)
        String address,

        @Size(max = 25)
        String phone,

        Boolean active
) {}

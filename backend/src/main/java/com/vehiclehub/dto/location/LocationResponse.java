package com.vehiclehub.dto.location;

import com.vehiclehub.model.Location;

public record LocationResponse(
        Long id,
        String name,
        String city,
        String address,
        String phone,
        boolean active
) {
    public static LocationResponse from(Location loc) {
        return new LocationResponse(
                loc.getId(),
                loc.getName(),
                loc.getCity(),
                loc.getAddress(),
                loc.getPhone(),
                loc.isActive()
        );
    }
}

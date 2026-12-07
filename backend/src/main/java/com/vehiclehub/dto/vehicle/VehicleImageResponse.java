package com.vehiclehub.dto.vehicle;

import com.vehiclehub.model.VehicleImage;

public record VehicleImageResponse(
        Long id,
        String imageUrl,
        String caption,
        boolean primary,
        Integer sortOrder
) {
    public static VehicleImageResponse from(VehicleImage img) {
        return new VehicleImageResponse(
                img.getId(),
                img.getImageUrl(),
                img.getCaption(),
                img.isPrimary(),
                img.getSortOrder()
        );
    }
}

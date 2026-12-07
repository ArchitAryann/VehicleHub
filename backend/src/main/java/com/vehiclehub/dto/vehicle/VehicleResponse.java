package com.vehiclehub.dto.vehicle;

import com.vehiclehub.model.Vehicle;
import com.vehiclehub.model.enums.FuelType;
import com.vehiclehub.model.enums.TransmissionType;
import com.vehiclehub.model.enums.VehicleCategory;
import com.vehiclehub.model.enums.VehicleStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record VehicleResponse(
        Long id,
        String brand,
        String model,
        String registrationNumber,
        VehicleCategory category,
        FuelType fuelType,
        TransmissionType transmission,
        Integer seatingCapacity,
        String mileage,
        BigDecimal pricePerDay,
        BigDecimal securityDeposit,
        Long locationId,
        String locationName,
        String locationCity,
        String description,
        String primaryImageUrl,
        VehicleStatus status,
        List<VehicleImageResponse> images,
        Double averageRating,
        long reviewCount,
        Instant createdAt
) {
    public static VehicleResponse from(Vehicle v, Double avgRating, long reviewCount) {
        List<VehicleImageResponse> imgList = v.getImages() == null
                ? List.of()
                : v.getImages().stream().map(VehicleImageResponse::from).toList();
        return new VehicleResponse(
                v.getId(),
                v.getBrand(),
                v.getModel(),
                v.getRegistrationNumber(),
                v.getCategory(),
                v.getFuelType(),
                v.getTransmission(),
                v.getSeatingCapacity(),
                v.getMileage(),
                v.getPricePerDay(),
                v.getSecurityDeposit(),
                v.getLocation().getId(),
                v.getLocation().getName(),
                v.getLocation().getCity(),
                v.getDescription(),
                v.getPrimaryImageUrl(),
                v.getStatus(),
                imgList,
                avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : 0.0,
                reviewCount,
                v.getCreatedAt()
        );
    }
}

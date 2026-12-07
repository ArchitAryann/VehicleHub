package com.vehiclehub.dto.inspection;

import com.vehiclehub.model.Inspection;
import com.vehiclehub.model.enums.InspectionType;

import java.math.BigDecimal;
import java.time.Instant;

public record InspectionResponse(
        Long id,
        Long bookingId,
        String bookingReference,
        Long vehicleId,
        String vehicleName,
        String inspectorName,
        InspectionType inspectionType,
        String fuelLevel,
        Integer odometerReading,
        String exteriorCondition,
        String interiorCondition,
        String damageNotes,
        BigDecimal extraCharges,
        Instant inspectedAt
) {
    public static InspectionResponse from(Inspection i) {
        return new InspectionResponse(
                i.getId(),
                i.getBooking().getId(),
                i.getBooking().getBookingReference(),
                i.getVehicle().getId(),
                i.getVehicle().getBrand() + " " + i.getVehicle().getModel(),
                i.getInspector().getFullName(),
                i.getInspectionType(),
                i.getFuelLevel(),
                i.getOdometerReading(),
                i.getExteriorCondition(),
                i.getInteriorCondition(),
                i.getDamageNotes(),
                i.getExtraCharges(),
                i.getInspectedAt()
        );
    }
}

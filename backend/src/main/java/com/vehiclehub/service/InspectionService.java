package com.vehiclehub.service;

import com.vehiclehub.dto.inspection.InspectionRequest;
import com.vehiclehub.dto.inspection.InspectionResponse;
import com.vehiclehub.exception.BadRequestException;
import com.vehiclehub.exception.ConflictException;
import com.vehiclehub.exception.ForbiddenException;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.model.Booking;
import com.vehiclehub.model.Inspection;
import com.vehiclehub.model.User;
import com.vehiclehub.model.enums.BookingStatus;
import com.vehiclehub.repository.BookingRepository;
import com.vehiclehub.repository.InspectionRepository;
import com.vehiclehub.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InspectionService {

    private final InspectionRepository inspectionRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public InspectionService(
            InspectionRepository inspectionRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository
    ) {
        this.inspectionRepository = inspectionRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public InspectionResponse recordInspection(Long inspectorId, InspectionRequest request) {
        Booking booking = bookingRepository.findDetailedById(request.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        if (booking.getStatus() != BookingStatus.CONFIRMED && booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BadRequestException("Inspections can only be recorded for confirmed or completed bookings.");
        }
        if (inspectionRepository.findByBookingIdAndInspectionType(booking.getId(), request.inspectionType()).isPresent()) {
            throw new ConflictException(request.inspectionType() + " inspection already exists for this booking.");
        }

        User inspector = userRepository.findById(inspectorId)
                .orElseThrow(() -> new ResourceNotFoundException("Inspector not found."));

        Inspection inspection = new Inspection();
        inspection.setBooking(booking);
        inspection.setVehicle(booking.getVehicle());
        inspection.setInspector(inspector);
        inspection.setInspectionType(request.inspectionType());
        inspection.setFuelLevel(request.fuelLevel().trim());
        inspection.setOdometerReading(request.odometerReading());
        inspection.setExteriorCondition(request.exteriorCondition().trim());
        inspection.setInteriorCondition(request.interiorCondition().trim());
        inspection.setDamageNotes(request.damageNotes() != null ? request.damageNotes().trim() : null);
        inspection.setExtraCharges(request.extraCharges() != null ? request.extraCharges() : BigDecimal.ZERO);

        return InspectionResponse.from(inspectionRepository.save(inspection));
    }

    @Transactional(readOnly = true)
    public List<InspectionResponse> getAllInspections() {
        return inspectionRepository.findAllDetailed().stream()
                .map(InspectionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InspectionResponse> getInspectionsForBooking(Long bookingId, Long requesterId, boolean isAdmin) {
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (!isAdmin && !booking.getCustomer().getId().equals(requesterId)) {
            throw new ForbiddenException("You do not have permission to view these inspections.");
        }
        return inspectionRepository.findByBookingIdDetailed(bookingId).stream()
                .map(InspectionResponse::from)
                .toList();
    }
}

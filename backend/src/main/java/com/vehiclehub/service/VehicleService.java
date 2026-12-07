package com.vehiclehub.service;

import com.vehiclehub.dto.vehicle.DateRangeDTO;
import com.vehiclehub.dto.vehicle.VehicleAvailabilityResponse;
import com.vehiclehub.dto.vehicle.VehicleRequest;
import com.vehiclehub.dto.vehicle.VehicleResponse;
import com.vehiclehub.exception.BadRequestException;
import com.vehiclehub.exception.ConflictException;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.model.Location;
import com.vehiclehub.model.Maintenance;
import com.vehiclehub.model.Vehicle;
import com.vehiclehub.model.VehicleImage;
import com.vehiclehub.model.enums.MaintenanceStatus;
import com.vehiclehub.model.enums.VehicleCategory;
import com.vehiclehub.model.enums.VehicleStatus;
import com.vehiclehub.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final LocationRepository locationRepository;
    private final BookingRepository bookingRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final ReviewRepository reviewRepository;

    public VehicleService(
            VehicleRepository vehicleRepository,
            LocationRepository locationRepository,
            BookingRepository bookingRepository,
            MaintenanceRepository maintenanceRepository,
            ReviewRepository reviewRepository
    ) {
        this.vehicleRepository = vehicleRepository;
        this.locationRepository = locationRepository;
        this.bookingRepository = bookingRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> searchVehicles(
            VehicleCategory category,
            VehicleStatus status,
            Long locationId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String keyword,
            LocalDate pickupDate,
            LocalDate returnDate,
            boolean includeInactive
    ) {
        if (pickupDate != null || returnDate != null) {
            PricingUtils.validateRentalDates(pickupDate, returnDate);
        }

        List<Vehicle> vehicles = vehicleRepository.searchVehicles(
                category,
                status,
                locationId,
                minPrice,
                maxPrice,
                keyword != null ? keyword.trim() : null,
                includeInactive
        );

        if (pickupDate != null && returnDate != null) {
            vehicles = vehicles.stream()
                    .filter(v -> v.getStatus() == VehicleStatus.AVAILABLE)
                    .filter(v -> !maintenanceRepository.existsOverlappingMaintenance(v.getId(), pickupDate, returnDate))
                    .filter(v -> !bookingRepository.existsOverlappingActiveBooking(v.getId(), pickupDate, returnDate))
                    .toList();
        }

        return vehicles.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        // Touch lazy location & images within transaction
        vehicle.getLocation().getName();
        vehicle.getImages().size();
        return toResponse(vehicle);
    }

    @Transactional(readOnly = true)
    public VehicleAvailabilityResponse checkAvailability(Long vehicleId, LocalDate pickupDate, LocalDate returnDate) {
        PricingUtils.validateRentalDates(pickupDate, returnDate);

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        int totalDays = PricingUtils.calculateTotalDays(pickupDate, returnDate);
        BigDecimal baseAmount = vehicle.getPricePerDay().multiply(BigDecimal.valueOf(totalDays));
        BigDecimal taxAmount = PricingUtils.calculateTax(baseAmount);
        BigDecimal rentalTotal = baseAmount.add(taxAmount);
        BigDecimal payableNow = rentalTotal.add(vehicle.getSecurityDeposit());

        if (vehicle.getStatus() == VehicleStatus.INACTIVE) {
            return new VehicleAvailabilityResponse(vehicleId, false, "This vehicle is currently inactive.",
                    pickupDate, returnDate, totalDays, vehicle.getPricePerDay(), baseAmount, taxAmount,
                    rentalTotal, vehicle.getSecurityDeposit(), payableNow);
        }
        if (vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            return new VehicleAvailabilityResponse(vehicleId, false, "This vehicle is currently under maintenance.",
                    pickupDate, returnDate, totalDays, vehicle.getPricePerDay(), baseAmount, taxAmount,
                    rentalTotal, vehicle.getSecurityDeposit(), payableNow);
        }
        if (maintenanceRepository.existsOverlappingMaintenance(vehicleId, pickupDate, returnDate)) {
            return new VehicleAvailabilityResponse(vehicleId, false, "Vehicle has scheduled maintenance during selected dates.",
                    pickupDate, returnDate, totalDays, vehicle.getPricePerDay(), baseAmount, taxAmount,
                    rentalTotal, vehicle.getSecurityDeposit(), payableNow);
        }
        if (bookingRepository.existsOverlappingActiveBooking(vehicleId, pickupDate, returnDate)) {
            return new VehicleAvailabilityResponse(vehicleId, false, "Vehicle is already booked for the selected dates.",
                    pickupDate, returnDate, totalDays, vehicle.getPricePerDay(), baseAmount, taxAmount,
                    rentalTotal, vehicle.getSecurityDeposit(), payableNow);
        }

        return new VehicleAvailabilityResponse(vehicleId, true, "Vehicle is available for your selected dates.",
                pickupDate, returnDate, totalDays, vehicle.getPricePerDay(), baseAmount, taxAmount,
                rentalTotal, vehicle.getSecurityDeposit(), payableNow);
    }

    @Transactional(readOnly = true)
    public List<DateRangeDTO> getBlockedDates(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + vehicleId);
        }
        LocalDate today = LocalDate.now();
        List<DateRangeDTO> blocked = new ArrayList<>();

        bookingRepository.findUpcomingBlockedBookingsForVehicle(vehicleId, today)
                .forEach(b -> blocked.add(new DateRangeDTO(b.getPickupDate(), b.getReturnDate(), "BOOKED")));

        for (Maintenance m : maintenanceRepository.findByVehicleIdOrderByStartDateDesc(vehicleId)) {
            if ((m.getStatus() == MaintenanceStatus.SCHEDULED || m.getStatus() == MaintenanceStatus.IN_PROGRESS)
                    && !m.getEndDate().isBefore(today)) {
                blocked.add(new DateRangeDTO(m.getStartDate(), m.getEndDate(), "MAINTENANCE"));
            }
        }
        return blocked;
    }

    @Transactional
    public VehicleResponse createVehicle(VehicleRequest request) {
        String regNo = request.registrationNumber().trim().toUpperCase();
        if (vehicleRepository.existsByRegistrationNumberIgnoreCase(regNo)) {
            throw new ConflictException("A vehicle with registration number " + regNo + " already exists.");
        }

        Location location = locationRepository.findById(request.locationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found with id: " + request.locationId()));

        Vehicle vehicle = new Vehicle();
        applyRequestToVehicle(vehicle, request, regNo, location);
        if (request.status() != null) {
            vehicle.setStatus(request.status());
        } else {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
        }

        Vehicle saved = vehicleRepository.save(vehicle);
        return toResponse(saved);
    }

    @Transactional
    public VehicleResponse updateVehicle(Long id, VehicleRequest request) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        String regNo = request.registrationNumber().trim().toUpperCase();
        vehicleRepository.findByRegistrationNumberIgnoreCase(regNo).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ConflictException("Another vehicle already uses registration number " + regNo);
            }
        });

        Location location = locationRepository.findById(request.locationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found with id: " + request.locationId()));

        applyRequestToVehicle(vehicle, request, regNo, location);
        if (request.status() != null) {
            vehicle.setStatus(request.status());
        }

        Vehicle saved = vehicleRepository.save(vehicle);
        return toResponse(saved);
    }

    @Transactional
    public VehicleResponse updateVehicleStatus(Long id, VehicleStatus status) {
        if (status == null) {
            throw new BadRequestException("Status is required.");
        }
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        vehicle.setStatus(status);
        return toResponse(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleResponse deactivateVehicle(Long id) {
        return updateVehicleStatus(id, VehicleStatus.INACTIVE);
    }

    private void applyRequestToVehicle(Vehicle vehicle, VehicleRequest request, String regNo, Location location) {
        vehicle.setBrand(request.brand().trim());
        vehicle.setModel(request.model().trim());
        vehicle.setRegistrationNumber(regNo);
        vehicle.setCategory(request.category());
        vehicle.setFuelType(request.fuelType());
        vehicle.setTransmission(request.transmission());
        vehicle.setSeatingCapacity(request.seatingCapacity());
        vehicle.setMileage(request.mileage().trim());
        vehicle.setPricePerDay(request.pricePerDay());
        vehicle.setSecurityDeposit(request.securityDeposit());
        vehicle.setLocation(location);
        vehicle.setDescription(request.description() != null ? request.description().trim() : null);

        String primaryUrl = (request.primaryImageUrl() != null && !request.primaryImageUrl().isBlank())
                ? request.primaryImageUrl().trim()
                : defaultImageForCategory(request.category());
        vehicle.setPrimaryImageUrl(primaryUrl);

        vehicle.getImages().clear();
        VehicleImage primaryImg = new VehicleImage();
        primaryImg.setVehicle(vehicle);
        primaryImg.setImageUrl(primaryUrl);
        primaryImg.setCaption("Primary View");
        primaryImg.setPrimary(true);
        primaryImg.setSortOrder(1);
        vehicle.getImages().add(primaryImg);

        if (request.additionalImageUrls() != null) {
            int order = 2;
            for (String url : request.additionalImageUrls()) {
                if (url != null && !url.isBlank() && !url.trim().equals(primaryUrl)) {
                    VehicleImage extra = new VehicleImage();
                    extra.setVehicle(vehicle);
                    extra.setImageUrl(url.trim());
                    extra.setCaption("Gallery View " + order);
                    extra.setPrimary(false);
                    extra.setSortOrder(order++);
                    vehicle.getImages().add(extra);
                }
            }
        }
    }

    private String defaultImageForCategory(VehicleCategory category) {
        return switch (category) {
            case CAR -> "/assets/vehicles/car-sedan.svg";
            case BIKE -> "/assets/vehicles/bike-cruiser.svg";
            case SCOOTER -> "/assets/vehicles/scooter-ev.svg";
        };
    }

    private VehicleResponse toResponse(Vehicle vehicle) {
        Double avg = reviewRepository.findAverageRatingByVehicleId(vehicle.getId());
        long count = reviewRepository.countByVehicleId(vehicle.getId());
        return VehicleResponse.from(vehicle, avg, count);
    }
}

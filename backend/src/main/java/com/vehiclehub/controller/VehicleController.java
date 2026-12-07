package com.vehiclehub.controller;

import com.vehiclehub.dto.vehicle.DateRangeDTO;
import com.vehiclehub.dto.vehicle.VehicleAvailabilityResponse;
import com.vehiclehub.dto.vehicle.VehicleResponse;
import com.vehiclehub.model.enums.VehicleCategory;
import com.vehiclehub.model.enums.VehicleStatus;
import com.vehiclehub.service.VehicleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> listVehicles(
            @RequestParam(required = false) VehicleCategory category,
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate
    ) {
        return ResponseEntity.ok(vehicleService.searchVehicles(
                category, status, locationId, minPrice, maxPrice, keyword, pickupDate, returnDate, false));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicle(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.getVehicleById(id));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<VehicleAvailabilityResponse> checkAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate
    ) {
        return ResponseEntity.ok(vehicleService.checkAvailability(id, pickupDate, returnDate));
    }

    @GetMapping("/{id}/blocked-dates")
    public ResponseEntity<List<DateRangeDTO>> getBlockedDates(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.getBlockedDates(id));
    }
}

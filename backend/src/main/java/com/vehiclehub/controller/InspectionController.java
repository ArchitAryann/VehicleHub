package com.vehiclehub.controller;

import com.vehiclehub.config.CustomUserDetails;
import com.vehiclehub.config.SecurityUtils;
import com.vehiclehub.dto.inspection.InspectionRequest;
import com.vehiclehub.dto.inspection.InspectionResponse;
import com.vehiclehub.model.enums.Role;
import com.vehiclehub.service.InspectionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inspections")
public class InspectionController {

    private final InspectionService inspectionService;

    public InspectionController(InspectionService inspectionService) {
        this.inspectionService = inspectionService;
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<InspectionResponse>> getForBooking(@PathVariable Long bookingId) {
        CustomUserDetails details = SecurityUtils.getCurrentUserDetails();
        boolean isAdmin = details.getRole() == Role.ADMIN;
        return ResponseEntity.ok(inspectionService.getInspectionsForBooking(bookingId, details.getId(), isAdmin));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InspectionResponse>> getAll() {
        return ResponseEntity.ok(inspectionService.getAllInspections());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InspectionResponse> create(@Valid @RequestBody InspectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inspectionService.recordInspection(SecurityUtils.getCurrentUserId(), request));
    }
}

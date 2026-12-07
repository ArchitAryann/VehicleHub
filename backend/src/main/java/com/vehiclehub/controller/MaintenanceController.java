package com.vehiclehub.controller;

import com.vehiclehub.config.SecurityUtils;
import com.vehiclehub.dto.maintenance.MaintenanceRequest;
import com.vehiclehub.dto.maintenance.MaintenanceResponse;
import com.vehiclehub.model.enums.MaintenanceStatus;
import com.vehiclehub.service.MaintenanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/maintenance")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping
    public ResponseEntity<List<MaintenanceResponse>> getAll() {
        return ResponseEntity.ok(maintenanceService.getAllMaintenance());
    }

    @PostMapping
    public ResponseEntity<MaintenanceResponse> create(@Valid @RequestBody MaintenanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(maintenanceService.createMaintenance(SecurityUtils.getCurrentUserId(), request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<MaintenanceResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        MaintenanceStatus status = MaintenanceStatus.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(maintenanceService.updateMaintenanceStatus(id, status));
    }
}

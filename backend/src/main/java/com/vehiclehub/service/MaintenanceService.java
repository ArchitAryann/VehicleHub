package com.vehiclehub.service;

import com.vehiclehub.dto.maintenance.MaintenanceRequest;
import com.vehiclehub.dto.maintenance.MaintenanceResponse;
import com.vehiclehub.exception.BadRequestException;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.model.Maintenance;
import com.vehiclehub.model.User;
import com.vehiclehub.model.Vehicle;
import com.vehiclehub.model.enums.MaintenanceStatus;
import com.vehiclehub.model.enums.VehicleStatus;
import com.vehiclehub.repository.MaintenanceRepository;
import com.vehiclehub.repository.UserRepository;
import com.vehiclehub.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public MaintenanceService(
            MaintenanceRepository maintenanceRepository,
            VehicleRepository vehicleRepository,
            UserRepository userRepository
    ) {
        this.maintenanceRepository = maintenanceRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponse> getAllMaintenance() {
        return maintenanceRepository.findAllDetailed().stream()
                .map(MaintenanceResponse::from)
                .toList();
    }

    @Transactional
    public MaintenanceResponse createMaintenance(Long adminId, MaintenanceRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("Maintenance end date cannot be before start date.");
        }
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found."));

        MaintenanceStatus status = request.status() != null ? request.status() : MaintenanceStatus.SCHEDULED;

        Maintenance m = new Maintenance();
        m.setVehicle(vehicle);
        m.setMaintenanceType(request.maintenanceType().trim());
        m.setDescription(request.description().trim());
        m.setServiceCenter(request.serviceCenter().trim());
        m.setCost(request.cost());
        m.setStartDate(request.startDate());
        m.setEndDate(request.endDate());
        m.setStatus(status);
        m.setCreatedBy(admin);

        Maintenance saved = maintenanceRepository.save(m);
        syncVehicleStatus(vehicle);
        return MaintenanceResponse.from(saved);
    }

    @Transactional
    public MaintenanceResponse updateMaintenanceStatus(Long id, MaintenanceStatus status) {
        if (status == null) {
            throw new BadRequestException("Status is required.");
        }
        Maintenance m = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found."));
        m.setStatus(status);
        Maintenance saved = maintenanceRepository.save(m);
        syncVehicleStatus(saved.getVehicle());
        saved.getCreatedBy().getFullName();
        return MaintenanceResponse.from(saved);
    }

    private void syncVehicleStatus(Vehicle vehicle) {
        if (vehicle.getStatus() == VehicleStatus.INACTIVE) {
            return;
        }
        boolean hasInProgress = maintenanceRepository.findByVehicleIdOrderByStartDateDesc(vehicle.getId())
                .stream()
                .anyMatch(item -> item.getStatus() == MaintenanceStatus.IN_PROGRESS);
        vehicle.setStatus(hasInProgress ? VehicleStatus.MAINTENANCE : VehicleStatus.AVAILABLE);
        vehicleRepository.save(vehicle);
    }
}

package com.vehiclehub.service;

import com.vehiclehub.dto.location.LocationRequest;
import com.vehiclehub.dto.location.LocationResponse;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.model.Location;
import com.vehiclehub.repository.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LocationService {

    private final LocationRepository locationRepository;

    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> getActiveLocations() {
        return locationRepository.findByActiveTrueOrderByCityAscNameAsc()
                .stream()
                .map(LocationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> getAllLocations() {
        return locationRepository.findAllByOrderByCityAscNameAsc()
                .stream()
                .map(LocationResponse::from)
                .toList();
    }

    @Transactional
    public LocationResponse createLocation(LocationRequest request) {
        Location loc = new Location();
        loc.setName(request.name().trim());
        loc.setCity(request.city().trim());
        loc.setAddress(request.address().trim());
        loc.setPhone(request.phone() != null ? request.phone().trim() : null);
        loc.setActive(request.active() == null || request.active());
        return LocationResponse.from(locationRepository.save(loc));
    }

    @Transactional
    public LocationResponse updateLocation(Long id, LocationRequest request) {
        Location loc = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found with id: " + id));
        loc.setName(request.name().trim());
        loc.setCity(request.city().trim());
        loc.setAddress(request.address().trim());
        loc.setPhone(request.phone() != null ? request.phone().trim() : null);
        if (request.active() != null) {
            loc.setActive(request.active());
        }
        return LocationResponse.from(locationRepository.save(loc));
    }
}

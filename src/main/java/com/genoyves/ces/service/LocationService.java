package com.genoyves.ces.service;

import com.genoyves.ces.entity.Location;
import com.genoyves.ces.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LocationService {

    private final LocationRepository locationRepository;

    public Location findOrCreateLocation(Location location) {
        if (location == null) {
            return null;
        }

        // Validate hierarchy before processing
        location.validateHierarchy();

        // Check if location has cell and village for complete lookup
        if (location.getCell() != null && !location.getCell().trim().isEmpty() &&
                location.getVillage() != null && !location.getVillage().trim().isEmpty()) {
            Optional<Location> existing = locationRepository
                    .findByDistrictAndSectorAndCellAndVillage(
                            location.getDistrict(),
                            location.getSector(),
                            location.getCell(),
                            location.getVillage());
            if (existing.isPresent()) {
                return existing.get();
            }
        } else if (location.getCell() != null && !location.getCell().trim().isEmpty()) {
            // Check for district, sector, cell combination
            Optional<Location> existing = locationRepository
                    .findByDistrictAndSectorAndCell(
                            location.getDistrict(),
                            location.getSector(),
                            location.getCell());
            if (existing.isPresent()) {
                return existing.get();
            }
        } else {
            // Fallback to district and sector only
            Optional<Location> existing = locationRepository
                    .findByDistrictAndSector(location.getDistrict(), location.getSector());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        // Create new location if not found
        return locationRepository.save(location);
    }

    @Transactional(readOnly = true)
    public Optional<Location> findById(Long id) {
        return locationRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Location> findByDistrictAndSector(String district, String sector) {
        return locationRepository.findByDistrictAndSector(district, sector);
    }

    @Transactional(readOnly = true)
    public Optional<Location> findByDistrictAndSectorAndCellAndVillage(
            String district, String sector, String cell, String village) {
        return locationRepository.findByDistrictAndSectorAndCellAndVillage(district, sector, cell, village);
    }

    public Location addCoordinateToLocation(Long locationId, Double latitude, Double longitude) {
        Optional<Location> locationOpt = findById(locationId);
        if (locationOpt.isPresent()) {
            Location location = locationOpt.get();
            location.addCoordinate(latitude, longitude);
            return locationRepository.save(location);
        }
        throw new IllegalArgumentException("Location not found with id: " + locationId);
    }
}
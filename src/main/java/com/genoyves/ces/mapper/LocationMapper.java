package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.request.LocationRequestDto;
import com.genoyves.ces.dto.response.LocationResponseDto;
import com.genoyves.ces.entity.Coordinate;
import com.genoyves.ces.entity.Location;
import org.springframework.stereotype.Component;

@Component
public class LocationMapper {

    public Location toEntity(LocationRequestDto dto) {
        Location location = new Location();
        location.setDistrict(dto.getDistrict());
        location.setSector(dto.getSector());
        location.setCell(dto.getCell());
        location.setVillage(dto.getVillage());

        // Add coordinate if provided
        if (dto.getLatitude() != null && dto.getLongitude() != null) {
            location.addCoordinate(dto.getLatitude(), dto.getLongitude());
        }

        return location;
    }

    public LocationResponseDto toResponseDto(Location location) {
        if (location == null) return null;

        LocationResponseDto dto = new LocationResponseDto();
        dto.setId(location.getId());
        dto.setDistrict(location.getDistrict());
        dto.setSector(location.getSector());
        dto.setCell(location.getCell());
        dto.setVillage(location.getVillage());

        // Get the first coordinate if available (assuming primary coordinate)
        if (location.getCoordinates() != null && !location.getCoordinates().isEmpty()) {
            Coordinate firstCoordinate = location.getCoordinates().get(0);
            dto.setLatitude(firstCoordinate.getLatitude());
            dto.setLongitude(firstCoordinate.getLongitude());
        }

        return dto;
    }
}
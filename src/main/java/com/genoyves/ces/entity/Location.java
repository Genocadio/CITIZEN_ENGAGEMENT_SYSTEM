package com.genoyves.ces.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "locations",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"district", "sector"}),
                @UniqueConstraint(columnNames = {"district", "sector", "cell"}),
                @UniqueConstraint(columnNames = {"district", "sector", "cell", "village"})
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String district;

    @Column(nullable = false)
    private String sector;

    private String cell;

    private String village;

    @OneToMany(mappedBy = "location", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Coordinate> coordinates = new ArrayList<>();

    public Location(String district, String sector) {
        this.district = district;
        this.sector = sector;
    }

    public Location(String district, String sector, String cell) {
        this.district = district;
        this.sector = sector;
        this.cell = cell;
    }

    public Location(String district, String sector, String cell, String village) {
        this.district = district;
        this.sector = sector;
        this.cell = cell;
        this.village = village;
    }

    // Validation method to ensure proper hierarchy
    @PrePersist
    @PreUpdate
    public void validateHierarchy() {
        if (district == null || district.trim().isEmpty()) {
            throw new IllegalArgumentException("District is required");
        }
        if (sector == null || sector.trim().isEmpty()) {
            throw new IllegalArgumentException("Sector is required when district is provided");
        }
        if (village != null && !village.trim().isEmpty() &&
                (cell == null || cell.trim().isEmpty())) {
            throw new IllegalArgumentException("Cell is required when village is provided");
        }
    }


    public void addCoordinate(Double latitude, Double longitude) {
        Coordinate coordinate = new Coordinate(latitude, longitude, this);
        this.coordinates.add(coordinate);
    }
}
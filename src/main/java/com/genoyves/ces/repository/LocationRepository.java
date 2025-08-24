package com.genoyves.ces.repository;

import com.genoyves.ces.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {

    Optional<Location> findByDistrictAndSectorAndCellAndVillage(
        String district, String sector, String cell, String village);

    Optional<Location> findByDistrictAndSector(String district, String sector);

    Optional<Location> findByDistrictAndSectorAndCell(String district, String sector, String cell);


}
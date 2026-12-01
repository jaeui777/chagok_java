package com.example.chagok.parking_zone.repository;

import com.example.chagok.parking_zone.entity.ZoneEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ZoneRepository extends JpaRepository<ZoneEntity, Long> {

    List<ZoneEntity> findAllByFloor_FloorId(Long floorId);

    boolean existsByFloor_FloorIdAndZoneName(Long floorId, String zoneName);
}

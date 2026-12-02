package com.example.chagok.parking_zone.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chagok.parking_zone.model.entity.ZoneEntity;

import java.util.List;

public interface ZoneRepository extends JpaRepository<ZoneEntity, Long> {

    List<ZoneEntity> findAllByFloor_FloorId(Long floorId);

    boolean existsByFloor_FloorIdAndZoneName(Long floorId, String zoneName);
}

package com.example.chagok.vehicle.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chagok.vehicle.model.entity.VehicleEntity;

import java.util.Optional;

public interface VehicleRepository extends JpaRepository<VehicleEntity, Long> {

    Optional<VehicleEntity> findByPlateNumber(String plateNumber);

    boolean existsByPlateNumber(String plateNumber);
}

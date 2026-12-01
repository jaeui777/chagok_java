package com.example.chagok.parking_floor.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chagok.parking_floor.model.entity.FloorEntity;

// JpaRepository<엔티티, PK 타입>
public interface FloorRepository extends JpaRepository<FloorEntity, Long> {

}

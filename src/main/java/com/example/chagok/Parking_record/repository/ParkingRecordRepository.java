package com.example.chagok.Parking_record.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chagok.Parking_record.model.entity.ParkingRecordEntity;

// JpaRepository<엔티티, PK 타입>
public interface ParkingRecordRepository extends JpaRepository<ParkingRecordEntity, Long> {

}

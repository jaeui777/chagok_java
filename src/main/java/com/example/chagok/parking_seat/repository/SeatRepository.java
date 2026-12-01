package com.example.chagok.parking_seat.repository;

import com.example.chagok.parking_seat.entity.SeatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<SeatEntity, Long> {

    List<SeatEntity> findAllByZone_ZoneId(Long zoneId);

    List<SeatEntity> findAllByZone_Floor_FloorId(Long floorId);

    boolean existsByZone_ZoneIdAndSeatNo(Long zoneId, String seatNo);
}

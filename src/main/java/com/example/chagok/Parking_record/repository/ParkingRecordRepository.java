package com.example.chagok.Parking_record.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.chagok.Parking_record.model.entity.ParkingRecordEntity;
import com.example.chagok.Parking_record.model.entity.RecordStatus;

// JpaRepository<엔티티, PK 타입>
public interface ParkingRecordRepository extends JpaRepository<ParkingRecordEntity, Long> {

    // 관리자용: 한 지점의 기간 내 입차 기록 (status가 null이면 전체), 최근 입차 순
    // join fetch: 번호판을 같이 쓰므로 차량을 한 번에 가져옴 (기록마다 차량 조회가 따로 나가는 것 방지)
    @Query("""
            select r from ParkingRecordEntity r
            join fetch r.vehicle
            where r.branch.branchId = :branchId
              and r.entryTime >= :start and r.entryTime < :end
              and (:status is null or r.status = :status)
            order by r.entryTime desc
            """)
    List<ParkingRecordEntity> findBranchRecords(@Param("branchId") Long branchId,
            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end,
            @Param("status") RecordStatus status);

    // 회원용: 여러 차량의 기간 내 입차 기록 (status가 null이면 전체), 최근 입차 순
    @Query("""
            select r from ParkingRecordEntity r
            join fetch r.vehicle
            where r.vehicle.vehicleId in :vehicleIds
              and r.entryTime >= :start and r.entryTime < :end
              and (:status is null or r.status = :status)
            order by r.entryTime desc
            """)
    List<ParkingRecordEntity> findVehicleRecords(@Param("vehicleIds") List<Long> vehicleIds,
            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end,
            @Param("status") RecordStatus status);
}
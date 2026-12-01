package com.example.chagok.parking_floor.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chagok.parking_floor.model.entity.FloorEntity;

// JpaRepository<엔티티, PK 타입>
public interface FloorRepository extends JpaRepository<FloorEntity, Long> {

    // 한 지점의 모든 층을 층 순서대로 조회
    List<FloorEntity> findAllByBranch_BranchIdOrderByFloorOrderAsc(Long branchId);

    // 같은 지점 안에서 층 이름 중복 확인
    boolean existsByBranch_BranchIdAndFloorName(Long branchId, String floorName);
}

package com.example.chagok.register.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chagok.register.model.entity.RegisterEntity;

import java.util.List;
import java.util.Optional;

public interface RegisterRepository extends JpaRepository<RegisterEntity, Long> {

    List<RegisterEntity> findAllByMember_MemberId(Long memberId);

    Optional<RegisterEntity> findByMember_MemberIdAndVehicle_VehicleId(Long memberId, Long vehicleId);

    boolean existsByMember_MemberIdAndVehicle_VehicleId(Long memberId, Long vehicleId);
}

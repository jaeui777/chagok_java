package com.example.chagok.Register.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chagok.Register.model.entity.RegisterEntity;

import java.util.List;
import java.util.Optional;

public interface RegisterRepository extends JpaRepository<RegisterEntity, Long> {

    List<RegisterEntity> findAllByMember_MemberId(Long memberId);

    Optional<RegisterEntity> findByMember_MemberIdAndVehicle_VehicleId(Long memberId, Long vehicleId);

    boolean existsByMember_MemberIdAndVehicle_VehicleId(Long memberId, Long vehicleId);
}

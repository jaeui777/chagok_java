package com.example.chagok.register.service;

import com.example.chagok.member.model.entity.MemberEntity;
import com.example.chagok.register.model.dto.RegisterDto;
import com.example.chagok.register.model.entity.RegisterEntity;
import com.example.chagok.register.repository.RegisterRepository;
import com.example.chagok.vehicle.model.dto.VehicleDto;
import com.example.chagok.vehicle.model.entity.VehicleEntity;
import com.example.chagok.vehicle.repository.VehicleRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// 회원과 차량의 등록 관계를 조회하고 저장합니다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegisterService {

    private final RegisterRepository registerRepository;
    private final VehicleRepository vehicleRepository;
    private final EntityManager entityManager;

    // 회원 존재 여부를 확인하고 등록 차량 목록을 DTO로 반환합니다.
    public List<VehicleDto> getRegisteredVehicles(Long memberId) {
        findMember(memberId);
        return registerRepository.findAllByMember_MemberId(memberId).stream()
                .map(RegisterEntity::getVehicle)
                .map(VehicleDto::from)
                .toList();
    }

    // 회원·차량 존재 여부와 중복을 확인한 뒤 등록 관계를 저장합니다.
    @Transactional
    public RegisterDto createRegister(Long memberId, Long vehicleId) {
        MemberEntity member = findMember(memberId);
        if (vehicleId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "vehicleId가 필요합니다.");
        }
        VehicleEntity vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "차량을 찾을 수 없습니다."));
        if (registerRepository.existsByMember_MemberIdAndVehicle_VehicleId(memberId, vehicleId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "해당 회원에게 이미 등록된 차량입니다.");
        }
        try {
            RegisterEntity register = registerRepository.saveAndFlush(new RegisterEntity(member, vehicle));
            return RegisterDto.from(register);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "차량 등록 중복 또는 회원·차량 정보를 확인해 주세요.", exception);
        }
    }

    // 회원 ID의 입력 여부와 회원 존재 여부를 확인합니다.
    private MemberEntity findMember(Long memberId) {
        if (memberId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "memberId가 필요합니다.");
        }
        MemberEntity member = entityManager.find(MemberEntity.class, memberId);
        if (member == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다.");
        }
        return member;
    }
}

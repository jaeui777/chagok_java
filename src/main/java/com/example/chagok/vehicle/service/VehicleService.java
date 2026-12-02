package com.example.chagok.vehicle.service;

import com.example.chagok.vehicle.model.dto.VehicleDto;
import com.example.chagok.vehicle.model.entity.VehicleEntity;
import com.example.chagok.vehicle.model.entity.VehicleType;
import com.example.chagok.vehicle.repository.VehicleRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// 차량 정보 검증과 등록·조회·수정·삭제 로직을 처리합니다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final EntityManager entityManager;

    // 차량 번호 중복과 입력값을 확인한 뒤 차량을 저장합니다.
    @Transactional
    public VehicleDto createVehicle(String plateNumber, String vehicleSize, VehicleType vehicleType) {
        String plate = validatePlateNumber(plateNumber);
        validateVehicleSize(vehicleSize);
        checkDuplicatePlate(plate, null);
        VehicleType type = vehicleType == null ? VehicleType.NORMAL : vehicleType;
        return saveVehicle(new VehicleEntity(plate, vehicleSize, type));
    }

    // 차량 정보와 현재 주차면 ID를 DTO로 반환합니다.
    public VehicleDto getVehicle(Long vehicleId) {
        return VehicleDto.from(findVehicle(vehicleId));
    }

    // 요청에 포함된 차량 정보를 검증해 수정합니다.
    @Transactional
    public VehicleDto updateVehicle(Long vehicleId, String plateNumber, String vehicleSize, VehicleType vehicleType) {
        if (plateNumber == null && vehicleSize == null && vehicleType == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "수정할 차량 정보가 필요합니다.");
        }
        VehicleEntity vehicle = findVehicle(vehicleId);
        String plate = vehicle.getPlateNumber();
        if (plateNumber != null) {
            plate = validatePlateNumber(plateNumber);
            checkDuplicatePlate(plate, vehicleId);
        }
        validateVehicleSize(vehicleSize);
        String size = vehicleSize == null ? vehicle.getVehicleSize() : vehicleSize;
        VehicleType type = vehicleType == null ? vehicle.getVehicleType() : vehicleType;
        vehicle.changeDetails(plate, size, type);
        return saveVehicle(vehicle);
    }

    // 주차 중인 차량과 참조 데이터가 연결된 차량의 삭제를 제한합니다.
    @Transactional
    public void deleteVehicle(Long vehicleId) {
        VehicleEntity vehicle = findVehicle(vehicleId);
        if (vehicle.getSeat() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "현재 주차 중인 차량은 삭제할 수 없습니다.");
        }
        try {
            vehicleRepository.delete(vehicle);
            vehicleRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "등록 관계 또는 주차 기록이 연결된 차량입니다.", exception);
        }
    }

    // 차량을 조회하고, 없으면 404 오류를 반환합니다.
    private VehicleEntity findVehicle(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "차량을 찾을 수 없습니다."));
    }

    // 차량 번호의 공백을 정리하고 필수값과 길이를 검사합니다.
    private String validatePlateNumber(String plateNumber) {
        if (plateNumber == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "차량 번호가 필요합니다.");
        }
        String plate = plateNumber.replace(" ", "").trim();
        if (plate.isBlank() || plate.length() > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "차량 번호는 1~20자여야 합니다.");
        }
        return plate;
    }

    // 차량 크기 입력값의 최대 길이를 검사합니다.
    private void validateVehicleSize(String vehicleSize) {
        if (vehicleSize != null && vehicleSize.length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "차량 크기는 50자 이하여야 합니다.");
        }
    }

    // 수정 중인 차량을 제외하고 같은 번호판이 있는지 확인합니다.
    private void checkDuplicatePlate(String plateNumber, Long vehicleId) {
        // 공백이 포함된 기존 번호판 데이터도 같은 차량으로 비교합니다.
        long count = entityManager.createQuery("""
                select count(v) from VehicleEntity v
                where replace(v.plateNumber, ' ', '') = :plateNumber
                  and (:vehicleId is null or v.vehicleId <> :vehicleId)
                """, Long.class)
                .setParameter("plateNumber", plateNumber)
                .setParameter("vehicleId", vehicleId)
                .getSingleResult();
        if (count > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 등록된 차량 번호입니다.");
        }
    }

    // 차량을 DB에 저장하고 제약 조건 위반을 409 오류로 처리합니다.
    private VehicleDto saveVehicle(VehicleEntity vehicle) {
        try {
            return VehicleDto.from(vehicleRepository.saveAndFlush(vehicle));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 등록된 차량 번호입니다.", exception);
        }
    }
}

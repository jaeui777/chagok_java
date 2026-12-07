package com.example.chagok.parking_seat.service;

import com.example.chagok.auth.service.AccessChecker;
import com.example.chagok.config.jwt.LoginUser;
import com.example.chagok.branch.model.entity.BranchEntity;
import com.example.chagok.branch.model.entity.BranchStatus;
import com.example.chagok.parking_seat.model.dto.SeatDto;
import com.example.chagok.parking_seat.model.entity.OccupancyStatus;
import com.example.chagok.parking_seat.model.entity.SeatEntity;
import com.example.chagok.parking_seat.model.entity.SeatType;
import com.example.chagok.parking_seat.repository.SeatRepository;
import com.example.chagok.parking_zone.model.entity.ZoneEntity;
import com.example.chagok.parking_zone.repository.ZoneRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// 주차면 등록·수정과 빈자리 집계 로직을 처리합니다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SeatService {

    private final SeatRepository seatRepository;
    private final ZoneRepository zoneRepository;
    private final EntityManager entityManager;
    private final AccessChecker accessChecker;

    // 구역과 번호 중복을 확인한 뒤 주차면을 저장합니다.
    @Transactional
    public SeatDto createSeat(LoginUser loginUser, Long zoneId, String seatNo, SeatType seatType) {
        ZoneEntity zone = findZone(zoneId);
        accessChecker.checkAdminBranch(loginUser, zone.getFloor().getBranch().getBranchId());
        String number = validateSeatNo(seatNo);
        if (seatRepository.existsByZone_ZoneIdAndSeatNo(zoneId, number)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "해당 구역에 같은 주차면 번호가 있습니다.");
        }
        SeatType type = seatType == null ? SeatType.NORMAL : seatType;
        return saveSeat(new SeatEntity(zone, number, type));
    }

    // 구역의 주차면 목록을 조회해 DTO로 변환합니다.
    public List<SeatDto> getSeats(Long zoneId) {
        findZone(zoneId);
        return seatRepository.findAllByZone_ZoneId(zoneId).stream()
                .map(SeatDto::from)
                .toList();
    }

    // 요청에 포함된 번호와 유형을 검증해 수정합니다.
    @Transactional
    public SeatDto updateSeat(LoginUser loginUser, Long seatId, String seatNo, SeatType seatType) {
        if (seatNo == null && seatType == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "수정할 주차면 번호 또는 유형이 필요합니다.");
        }
        SeatEntity seat = findSeat(seatId);
        accessChecker.checkAdminBranch(loginUser, seat.getZone().getFloor().getBranch().getBranchId());
        String number = seatNo == null ? seat.getSeatNo() : validateSeatNo(seatNo);
        if (!number.equals(seat.getSeatNo())
                && seatRepository.existsByZone_ZoneIdAndSeatNo(seat.getZone().getZoneId(), number)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "해당 구역에 같은 주차면 번호가 있습니다.");
        }
        SeatType type = seatType == null ? seat.getSeatType() : seatType;
        seat.changeDetails(number, type);
        return saveSeat(seat);
    }

    // 전달받은 사용 여부를 주차면에 반영합니다.
    @Transactional
    public SeatDto changeActive(LoginUser loginUser, Long seatId, Boolean active) {
        if (active == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "active 값이 필요합니다.");
        }
        SeatEntity seat = findSeat(seatId);
        accessChecker.checkAdminBranch(loginUser, seat.getZone().getFloor().getBranch().getBranchId());
        seat.changeActive(active);
        return saveSeat(seat);
    }

    // 운영 중인 지점의 활성 층·구역·주차면 중 EMPTY인 자리만 셉니다.
    public long getRemainingSeats(Long branchId) {
        if (entityManager.find(BranchEntity.class, branchId) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "지점을 찾을 수 없습니다.");
        }
        return entityManager.createQuery("""
                select count(s) from SeatEntity s
                where s.zone.floor.branch.branchId = :branchId
                  and s.zone.floor.branch.status = :branchStatus
                  and s.zone.floor.active = true
                  and s.zone.active = true
                  and s.active = true
                  and s.occupancyStatus = :occupancyStatus
                """, Long.class)
                .setParameter("branchId", branchId)
                .setParameter("branchStatus", BranchStatus.OPERATING)
                .setParameter("occupancyStatus", OccupancyStatus.EMPTY)
                .getSingleResult();
    }

    // 주차면을 조회하고, 없으면 404 오류를 반환합니다.
    private SeatEntity findSeat(Long seatId) {
        return seatRepository.findById(seatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "주차면을 찾을 수 없습니다."));
    }

    // 구역 ID의 입력 여부와 구역 존재 여부를 확인합니다.
    private ZoneEntity findZone(Long zoneId) {
        if (zoneId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "zoneId가 필요합니다.");
        }
        return zoneRepository.findById(zoneId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "구역을 찾을 수 없습니다."));
    }

    // 주차면 번호의 필수값과 길이를 검사하고 양끝 공백을 제거합니다.
    private String validateSeatNo(String seatNo) {
        if (seatNo == null || seatNo.isBlank() || seatNo.trim().length() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "주차면 번호는 1~10자여야 합니다.");
        }
        return seatNo.trim();
    }

    // 주차면을 DB에 저장하고 제약 조건 위반을 409 오류로 처리합니다.
    private SeatDto saveSeat(SeatEntity seat) {
        try {
            return SeatDto.from(seatRepository.saveAndFlush(seat));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "주차면 번호 중복 또는 연결된 구역을 확인해 주세요.", exception);
        }
    }
}

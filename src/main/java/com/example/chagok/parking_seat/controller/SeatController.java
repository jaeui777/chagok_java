package com.example.chagok.parking_seat.controller;

import com.example.chagok.parking_seat.model.dto.SeatDto;
import com.example.chagok.parking_seat.model.entity.SeatType;
import com.example.chagok.parking_seat.service.SeatService;
import com.example.chagok.config.jwt.LoginUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 주차면 관련 HTTP 요청을 받아 서비스에 전달합니다.
@RestController
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;

    // 구역에 새 주차면을 등록합니다.
    @PostMapping("/post_seats")
    public ResponseEntity<SeatDto> postSeat(@AuthenticationPrincipal LoginUser loginUser, @RequestBody CreateRequest request) {
        SeatDto seat = seatService.createSeat(loginUser, request.zoneId(), request.seatNo(), request.seatType());
        return ResponseEntity.status(HttpStatus.CREATED).body(seat);
    }

    // 해당 구역의 주차면 목록을 조회합니다.
    @GetMapping("/get_seats")
    public List<SeatDto> getSeats(@RequestParam("zoneId") Long zoneId) {
        return seatService.getSeats(zoneId);
    }

    // 주차면 번호와 유형을 수정합니다.
    @PatchMapping("/patch_seats")
    public SeatDto patchSeat(@AuthenticationPrincipal LoginUser loginUser, @RequestParam("seatId") Long seatId, @RequestBody UpdateRequest request) {
        return seatService.updateSeat(loginUser, seatId, request.seatNo(), request.seatType());
    }

    // 주차면 사용을 중지하거나 재개합니다.
    @PatchMapping("/active_seats")
    public SeatDto activeSeat(@AuthenticationPrincipal LoginUser loginUser, @RequestParam("seatId") Long seatId, @RequestBody ActiveRequest request) {
        return seatService.changeActive(loginUser, seatId, request.active());
    }

    // 지점에서 현재 이용 가능한 빈자리 수를 조회합니다.
    @GetMapping("/get_remainSeats")
    public RemainingSeatsResponse getRemainingSeats(@RequestParam("branchId") Long branchId) {
        return new RemainingSeatsResponse(branchId, seatService.getRemainingSeats(branchId));
    }

    // 주차면 등록 요청 데이터입니다.
    public record CreateRequest(Long zoneId, String seatNo, SeatType seatType) {
    }

    // 주차면 수정 요청 데이터입니다.
    public record UpdateRequest(String seatNo, SeatType seatType) {
    }

    // 사용 여부를 true 또는 false로 전달합니다.
    public record ActiveRequest(Boolean active) {
    }

    // 지점 ID와 남은 자리 수를 반환합니다.
    public record RemainingSeatsResponse(Long branchId, long remainingSeats) {
    }
}

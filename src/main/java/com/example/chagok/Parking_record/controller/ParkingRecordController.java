package com.example.chagok.Parking_record.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.example.chagok.config.jwt.LoginUser;
import com.example.chagok.Parking_record.model.dto.ParkingRecordDto;
import com.example.chagok.Parking_record.service.ParkingRecordService;
import com.example.chagok.Parking_record.service.ParkingRecordVideoService;
import com.example.chagok.Parking_record.service.ParkingRecordVideoService.Direction;
import com.example.chagok.Parking_record.service.ParkingRecordVideoService.VideoResult;

import lombok.RequiredArgsConstructor;

// 주차기록 관련 HTTP 요청을 받아 서비스에 전달
@RestController
@RequiredArgsConstructor
public class ParkingRecordController {

    private final ParkingRecordService parkingRecordService;
    private final ParkingRecordVideoService parkingRecordVideoService;

    @PostMapping(path = "/api/plate/entry", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public VideoResult recognizeEntry(@RequestParam("file") MultipartFile file) {
        return parkingRecordVideoService.recognize(file, Direction.IN);
    }

    @PostMapping(path = "/api/plate/exit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public VideoResult recognizeExit(@RequestParam("file") MultipartFile file) {
        return parkingRecordVideoService.recognize(file, Direction.OUT);
    }

    // 30. 주차기록 추가 (입차)
    @PostMapping("/post_record")
    public ResponseEntity<ParkingRecordDto> postRecord(@RequestBody ParkingRecordDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(parkingRecordService.createRecord(dto));
    }

    // 31. 주차기록 조회
    // 관리자는 자신이 소속된 지점만, 회원은 자기에게 등록된 차량의 기록만 (임시)
    @GetMapping("/get_record")
    public ParkingRecordDto getRecord(@AuthenticationPrincipal LoginUser loginUser, @RequestParam("recordId") Long recordId) {
        return parkingRecordService.getRecord(loginUser, recordId);
    }

    // 32. 주차기록의 주차 상태 업데이트
    @PatchMapping("/patch_record")
    public ParkingRecordDto patchRecord(@RequestParam("recordId") Long recordId, @RequestBody ParkingRecordDto dto) {
        return parkingRecordService.updateStatus(recordId, dto);
    }
}

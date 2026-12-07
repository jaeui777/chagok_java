package com.example.chagok.register.controller;

import com.example.chagok.vehicle.model.dto.VehicleDto;

import com.example.chagok.config.jwt.LoginUser;
import com.example.chagok.register.model.dto.RegisterDto;
import com.example.chagok.register.service.RegisterService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 회원의 차량 등록 관계에 대한 HTTP 요청을 처리합니다.
@RestController
@RequiredArgsConstructor
public class RegisterController {

    private final RegisterService registerService;

    // 회원에게 등록된 차량 정보를 조회합니다.
    @GetMapping("/get_register")
    public List<VehicleDto> getRegister(@AuthenticationPrincipal LoginUser loginUser, @RequestParam("memberId") Long memberId) {
        return registerService.getRegisteredVehicles(loginUser, memberId);
    }

    // 회원과 차량의 등록 관계를 추가합니다.
    @PostMapping("/post_register")
    public ResponseEntity<RegisterDto> postRegister(@AuthenticationPrincipal LoginUser loginUser, @RequestBody CreateRequest request) {
        RegisterDto register = registerService.createRegister(loginUser, request.memberId(), request.vehicleId());
        return ResponseEntity.status(HttpStatus.CREATED).body(register);
    }

    // 연결할 회원 ID와 차량 ID를 전달합니다.
    public record CreateRequest(Long memberId, Long vehicleId) {
    }
}

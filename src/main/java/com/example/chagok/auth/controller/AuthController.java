package com.example.chagok.auth.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.chagok.auth.dto.LoginRequest;
import com.example.chagok.auth.dto.LoginResponse;
import com.example.chagok.auth.service.AuthService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@RequiredArgsConstructor 
public class AuthController {
    private final AuthService authService;
    
    // 회원 로그인(성공 시 200 + 토큰 생성)
    @PostMapping("/login_member")
    public LoginResponse loginMember(@RequestBody LoginRequest request) {
        return authService.loginMember(request);
    }
    
    // 관리자 로그인(성공 시 200 + 토큰 생성)
    @PostMapping("/login_admin")
    public LoginResponse loginAdmin(@RequestBody LoginRequest request) {
        return authService.loginAdmin(request);
    }
    
}

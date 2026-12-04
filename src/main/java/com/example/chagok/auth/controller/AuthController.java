package com.example.chagok.auth.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.chagok.auth.dto.LoginRequest;
import com.example.chagok.auth.dto.LoginResponse;
import com.example.chagok.auth.service.AuthService;
import com.example.chagok.config.jwt.LoginUser;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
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
    // JWT로 인증된 사용자의 ID와 역할을 확인
    @GetMapping("/auth/user")
    public LoginUser getUser(
            @AuthenticationPrincipal LoginUser loginUser) {

        return loginUser;
    }
}

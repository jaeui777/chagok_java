package com.example.chagok.admin.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.chagok.admin.model.dto.AdminDto;
import com.example.chagok.admin.service.AdminService;

import lombok.RequiredArgsConstructor;

// 관리자 관련 HTTP 요청을 받아 서비스에 전달
@RestController
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // 33. 관리자 추가
    @PostMapping("/post_admin")
    public ResponseEntity<AdminDto> postAdmin(@RequestBody AdminDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createAdmin(dto));
    }

    // 34. 관리자 정보 조회
    @GetMapping("/get_admin")
    public AdminDto getAdmin(@RequestParam("adminId") Long adminId) {
        return adminService.getAdmin(adminId);
    }

    // 35. 관리자 정보 수정
    @PatchMapping("/patch_admin")
    public AdminDto patchAdmin(@RequestParam("adminId") Long adminId, @RequestBody AdminDto dto) {
        return adminService.updateAdmin(adminId, dto);
    }

    // 36. 관리자 삭제 (성공 시 204)
    @DeleteMapping("/delete_admin")
    public ResponseEntity<Void> deleteAdmin(@RequestParam("adminId") Long adminId) {
        adminService.deleteAdmin(adminId);
        return ResponseEntity.noContent().build();
    }

}

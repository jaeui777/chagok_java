package com.example.chagok.admin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chagok.admin.model.entity.AdminEntity;

// JpaRepository<엔티티, PK 타입>
public interface AdminRepository extends JpaRepository<AdminEntity, Long> {

    // 로그인할 때 아이디로 관리자 조회
    Optional<AdminEntity> findByLoginId(String loginId);

    // 관리자 등록할 때 아이디 중복 확인
    boolean existsByLoginId(String loginId);
}

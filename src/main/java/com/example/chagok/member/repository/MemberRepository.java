package com.example.chagok.member.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chagok.member.model.entity.MemberEntity;

// JpaRepository<엔티티, PK 타입>
public interface MemberRepository extends JpaRepository<MemberEntity, Long> {

    // 로그인할 때 아이디로 회원 조회
    Optional<MemberEntity> findByLoginId(String loginId);

    // 회원가입할 때 아이디 중복 확인
    boolean existsByLoginId(String loginId);
}

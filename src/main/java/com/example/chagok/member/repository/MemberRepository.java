package com.example.chagok.member.repository;

import java.util.Optional;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chagok.member.model.entity.MemberStatus;
import com.example.chagok.member.model.entity.MemberEntity;

// JpaRepository<엔티티, PK 타입>
public interface MemberRepository extends JpaRepository<MemberEntity, Long> {

    // 로그인할 때 아이디로 회원 조회
    Optional<MemberEntity> findByLoginId(String loginId);

    // 회원가입할 때 아이디 중복 확인
    boolean existsByLoginId(String loginId);

    // 탈퇴 회원 정리: 해당 상태이면서 updated_at이 기준 시각보다 이전인 회원
    List<MemberEntity> findAllByStatusAndUpdatedAtBefore(MemberStatus status, LocalDateTime time); 
}

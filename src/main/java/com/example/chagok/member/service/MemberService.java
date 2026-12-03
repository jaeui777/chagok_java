package com.example.chagok.member.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.chagok.member.model.dto.MemberDto;
import com.example.chagok.member.model.entity.MemberEntity;
import com.example.chagok.member.model.entity.MemberGrade;
import com.example.chagok.member.model.entity.MemberStatus;
import com.example.chagok.member.repository.MemberRepository;

import lombok.RequiredArgsConstructor;

// 회원가입·조회·수정·탈퇴 로직 (로그인은 auth/service/AuthService)
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // 25. 회원 추가(회원가입)
    @Transactional
    public MemberDto createMember(MemberDto dto) {
        if (isBlank(dto.getLoginId()) || isBlank(dto.getPassword()) || isBlank(dto.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "loginId, password, name이 필요합니다.");
        }
        if (memberRepository.existsByLoginId(dto.getLoginId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
        }
        dto.setMemberId(null); // 새로 만드는 것이므로 id는 DB가 정함
        dto.setPassword(passwordEncoder.encode(dto.getPassword())); // 평문 → BCrypt
        if (dto.getGrade() == null) dto.setGrade(MemberGrade.NORMAL);    // 기본값: 일반
        if (dto.getStatus() == null) dto.setStatus(MemberStatus.ACTIVE); // 기본값: 활성
        return MemberDto.entityToDto(memberRepository.save(dto.dtoToEntity()));
    }

    // 26. 회원정보 조회
    public MemberDto getMember(Long memberId) {
        return MemberDto.entityToDto(findMember(memberId));
    }

    // 27. 회원정보 수정 (보낸 값만 수정, 비밀번호는 암호화해서 저장)
    @Transactional
    public MemberDto updateMember(Long memberId, MemberDto dto) {
        MemberEntity member = findMember(memberId);

        // 탈퇴 회원은 수정 불가 (updated_at이 바뀌면 30일 뒤 자동 삭제 기준이 다시 시작되므로)
        if (member.getStatus() == MemberStatus.WITHDRAWN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "탈퇴한 회원은 수정할 수 없습니다.");
        }

        if (dto.getLoginId() != null && !dto.getLoginId().equals(member.getLoginId())) {
            if (memberRepository.existsByLoginId(dto.getLoginId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
            }
            member.setLoginId(dto.getLoginId());
        }
        if (!isBlank(dto.getPassword())) member.setPassword(passwordEncoder.encode(dto.getPassword()));
        if (dto.getName() != null) member.setName(dto.getName());
        if (dto.getPhone() != null) member.setPhone(dto.getPhone());
        if (dto.getGrade() != null) member.setGrade(dto.getGrade());
        if (dto.getStatus() != null) member.setStatus(dto.getStatus());

        return MemberDto.entityToDto(memberRepository.saveAndFlush(member));
    }

    // 28. 회원 삭제(회원탈퇴)
    // 실제로 행을 지우지 않고 status를 WITHDRAWN으로 바꿈 (탈퇴 회원 기록·차량 등록 기록 보존)
    // 로그인은 ACTIVE 회원만 허용하므로 탈퇴 후에는 로그인할 수 없음
    @Transactional
    public void deleteMember(Long memberId) {
        MemberEntity member = findMember(memberId);
        member.setStatus(MemberStatus.WITHDRAWN); // 이미 탈퇴 상태여도 그대로 WITHDRAWN 유지
    }

    // 회원을 찾고, 없으면 404
    private MemberEntity findMember(Long memberId) {
        if (memberId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "memberId가 필요합니다.");
        }
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다."));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

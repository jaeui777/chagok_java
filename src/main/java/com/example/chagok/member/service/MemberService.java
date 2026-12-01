package com.example.chagok.member.service;

import org.springframework.dao.DataIntegrityViolationException;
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

// 회원가입·조회·수정·탈퇴 로직 (로그인은 추후 작성)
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
    @Transactional
    public void deleteMember(Long memberId) {
        MemberEntity member = findMember(memberId);
        try {
            memberRepository.delete(member);
            memberRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "연결된 데이터가 있어 회원을 삭제할 수 없습니다.", e);
        }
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

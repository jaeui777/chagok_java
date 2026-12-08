package com.example.chagok.admin.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.example.chagok.admin.model.dto.AdminDto;
import com.example.chagok.admin.model.entity.AdminEntity;
import com.example.chagok.admin.repository.AdminRepository;
import com.example.chagok.branch.model.entity.BranchEntity;
import com.example.chagok.branch.repository.BranchRepository;

import lombok.RequiredArgsConstructor;

// 관리자 등록·조회·수정·삭제 로직
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

    private final AdminRepository adminRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;

    // 33. 관리자 추가 (body에 branchId 포함)
    @Transactional
    public AdminDto createAdmin(AdminDto dto) {
        if (isBlank(dto.getLoginId()) || isBlank(dto.getPassword()) || isBlank(dto.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "loginId, password, name이 필요합니다.");
        }
        BranchEntity branch = findBranch(dto.getBranchId());
        if (adminRepository.existsByLoginId(dto.getLoginId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
        }
        dto.setAdminId(null); // 새로 만드는 것이므로 id는 DB가 정함
        dto.setPassword(passwordEncoder.encode(dto.getPassword())); // 평문 → BCrypt
        return AdminDto.entityToDto(adminRepository.save(dto.dtoToEntity(branch)));
    }

    // 34. 관리자 정보 조회
    public AdminDto getAdmin(Long adminId) {
        return AdminDto.entityToDto(findAdmin(adminId));
    }

    // 35. 관리자 정보 수정 (아이디·비밀번호·이름·담당 지점, 보낸 값만 수정)
    @Transactional
    public AdminDto updateAdmin(Long adminId, AdminDto dto) {
        AdminEntity admin = findAdmin(adminId);

        if (dto.getLoginId() != null && !dto.getLoginId().equals(admin.getLoginId())) {
            if (adminRepository.existsByLoginId(dto.getLoginId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
            }
            admin.setLoginId(dto.getLoginId());
        }
        if (!isBlank(dto.getPassword())) admin.setPassword(passwordEncoder.encode(dto.getPassword()));
        if (dto.getName() != null) admin.setName(dto.getName());
        if (dto.getBranchId() != null) admin.setBranch(findBranch(dto.getBranchId())); // 담당 지점 변경

        return AdminDto.entityToDto(adminRepository.saveAndFlush(admin));
    }

    // 36. 관리자 삭제
    @Transactional
    public void deleteAdmin(Long adminId) {
        adminRepository.delete(findAdmin(adminId));
    }

    // 관리자를 찾고, 없으면 404
    private AdminEntity findAdmin(Long adminId) {
        if (adminId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "adminId가 필요합니다.");
        }
        return adminRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "관리자를 찾을 수 없습니다."));
    }

    // 지점을 찾고, 없으면 404
    private BranchEntity findBranch(Long branchId) {
        if (branchId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "branchId가 필요합니다.");
        }
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "지점을 찾을 수 없습니다."));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }


    ///////////////////// ======================================================/////////////////////////////////////////////////

    @GetMapping("/wook")
    public int wook(int number){
        wook(number);
        return 4;
    }




    ///////////////////// ======================================================/////////////////////////////////////////////////


}

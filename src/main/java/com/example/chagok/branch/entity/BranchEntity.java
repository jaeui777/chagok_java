package com.example.chagok.branch.entity;

import lombok.*;

import java.time.LocalTime;

import com.example.chagok.BaseTime;

import jakarta.persistence.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // 외부에서 빈 객체 X
@Table(name = "branch")
public class BranchEntity extends BaseTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "branch_id")
    private Long branchId;

    @Column(name = "branch_code", nullable = false, unique = true, length = 20)
    private String branchCode;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "open_time", nullable = false)
    private LocalTime openTime;

    @Column(name = "close_time", nullable = false)
    private LocalTime closeTime;

    // BranchStatus.java 에서 설정된 구조체를 따름 (OPERATING/PAUSED/CLOSED)
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BranchStatus status;

}
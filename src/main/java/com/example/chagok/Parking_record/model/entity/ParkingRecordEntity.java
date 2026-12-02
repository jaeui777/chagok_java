package com.example.chagok.Parking_record.model.entity;

import com.example.chagok.BaseTime;
import com.example.chagok.branch.model.entity.BranchEntity;
import com.example.chagok.parking_seat.model.entity.SeatEntity;
import com.example.chagok.vehicle.model.entity.VehicleEntity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // 외부에서 빈 객체를 만들지 못하도록 방지
@AllArgsConstructor(access = AccessLevel.PRIVATE) // 외부에서 이 클래스의 전체 필드 생성자를 직접 만드는 것만 방지(빌더 엔티티를 만드는 건 가능)
@Table(name = "parking_record")
@Builder
@Setter 
public class ParkingRecordEntity extends BaseTime {

    @Id
    @Setter(AccessLevel.NONE)// setter로 PK 바뀌는거 방지
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Long recordId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private BranchEntity branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id") // NULLABLE: 입차 직후·확인 전
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private SeatEntity seat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private VehicleEntity vehicle;

    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;

    @Column(name = "exit_time")
    private LocalDateTime exitTime; // 주차 중이면 NULL

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RecordStatus status;


}
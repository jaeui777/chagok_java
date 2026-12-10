package com.example.chagok.Parking_record.model.dto;

import java.time.LocalDateTime;

import com.example.chagok.Parking_record.model.entity.ParkingRecordEntity;
import com.example.chagok.Parking_record.model.entity.RecordStatus;
import com.example.chagok.branch.model.entity.BranchEntity;
import com.example.chagok.parking_seat.model.entity.SeatEntity;
import com.example.chagok.vehicle.model.entity.VehicleEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Builder 
@ToString 
@Getter 
@Setter 
@AllArgsConstructor
@NoArgsConstructor 
public class ParkingRecordDto {
    // PK
    private Long recordId;

    // 지점, 주차면(위치), 차량 번호(FK)
    private Long branchId;
    private Long seatId;
    private Long vehicleId;

    // 차량 번호판 (응답 전용: vehicle 테이블에서 가져와 채움, 요청으로 보내도 저장되지 않음)
    private String plateNumber;

    // 입차, 출차
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;

    // PARKED 주차 중
    // EXITED 출차
    // NEEDS_CHECK 확인 필요
    // ENTERED 입장(자리 찾는 중)
    private RecordStatus status;

    private LocalDateTime updatedAt;
    // 응답 전용: 요청으로 보낸 시각은 저장하지 않습니다.
    private LocalDateTime statusChangedAt;

    public ParkingRecordEntity dtoToEntity(BranchEntity branch, SeatEntity seat, VehicleEntity vehicle){
        return ParkingRecordEntity.builder()
                                    .recordId(this.recordId)
                                    .branch(branch)
                                    .seat(seat)
                                    .vehicle(vehicle)
                                    .entryTime(this.entryTime)
                                    .exitTime(this.exitTime)
                                    .status(this.status)
                                    .build();
    }

    public static ParkingRecordDto entityToDto(ParkingRecordEntity entity){
        return ParkingRecordDto.builder()
                                    .recordId(entity.getRecordId())
                                    .branchId(entity.getBranch().getBranchId())
                                    .seatId(entity.getSeat() == null ? null : entity.getSeat().getSeatId())
                                    .vehicleId(entity.getVehicle().getVehicleId())
                                    .plateNumber(entity.getVehicle().getPlateNumber())
                                    .entryTime(entity.getEntryTime())
                                    .exitTime(entity.getExitTime())
                                    .status(entity.getStatus())
                                    .updatedAt(entity.getUpdatedAt())
                                    .statusChangedAt(entity.getStatusChangedAt())
                                    .build();
    }
}

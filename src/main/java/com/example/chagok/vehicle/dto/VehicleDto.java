package com.example.chagok.vehicle.dto;

import com.example.chagok.vehicle.entity.VehicleEntity;
import com.example.chagok.vehicle.entity.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDto {

    private Long vehicleId;
    private String plateNumber;
    private String vehicleSize;
    private VehicleType vehicleType;
    private Long seatId;
    private LocalDateTime updatedAt;

    public static VehicleDto from(VehicleEntity vehicle) {
        return VehicleDto.builder()
                .vehicleId(vehicle.getVehicleId())
                .plateNumber(vehicle.getPlateNumber())
                .vehicleSize(vehicle.getVehicleSize())
                .vehicleType(vehicle.getVehicleType())
                .seatId(vehicle.getSeat() == null ? null : vehicle.getSeat().getSeatId())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }
}

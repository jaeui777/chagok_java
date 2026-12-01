package com.example.chagok.register.dto;

import com.example.chagok.register.entity.RegisterEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterDto {

    private Long registerId;
    private Long vehicleId;
    private Long memberId;
    private LocalDateTime registeredAt;

    public static RegisterDto from(RegisterEntity register) {
        return RegisterDto.builder()
                .registerId(register.getRegisterId())
                .vehicleId(register.getVehicle().getVehicleId())
                .memberId(register.getMember().getMemberId())
                .registeredAt(register.getRegisteredAt())
                .build();
    }
}

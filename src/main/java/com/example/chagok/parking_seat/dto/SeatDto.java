package com.example.chagok.parking_seat.dto;

import com.example.chagok.parking_seat.entity.OccupancyStatus;
import com.example.chagok.parking_seat.entity.SeatEntity;
import com.example.chagok.parking_seat.entity.SeatType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatDto {

    private Long seatId;
    private Long zoneId;
    private String seatNo;
    private SeatType seatType;
    private boolean active;
    private OccupancyStatus occupancyStatus;
    private LocalDateTime lastDetectedAt;
    private LocalDateTime updatedAt;

    public static SeatDto from(SeatEntity seat) {
        return SeatDto.builder()
                .seatId(seat.getSeatId())
                .zoneId(seat.getZone().getZoneId())
                .seatNo(seat.getSeatNo())
                .seatType(seat.getSeatType())
                .active(seat.isActive())
                .occupancyStatus(seat.getOccupancyStatus())
                .lastDetectedAt(seat.getLastDetectedAt())
                .updatedAt(seat.getUpdatedAt())
                .build();
    }
}

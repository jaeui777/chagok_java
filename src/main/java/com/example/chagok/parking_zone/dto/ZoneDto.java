package com.example.chagok.parking_zone.dto;

import com.example.chagok.parking_zone.entity.ZoneEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZoneDto {

    private Long zoneId;
    private Long floorId;
    private String zoneName;
    private boolean active;
    private String description;
    private LocalDateTime updatedAt;

    public static ZoneDto from(ZoneEntity zone) {
        return ZoneDto.builder()
                .zoneId(zone.getZoneId())
                .floorId(zone.getFloor().getFloorId())
                .zoneName(zone.getZoneName())
                .active(zone.isActive())
                .description(zone.getDescription())
                .updatedAt(zone.getUpdatedAt())
                .build();
    }
}

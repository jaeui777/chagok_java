package com.example.chagok.parking_zone.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "parking_zone", uniqueConstraints = {
        @UniqueConstraint(name = "uk_parking_zone_floor_name", columnNames = {"floor_id", "zone_name"})
})
@Getter
@Setter
@NoArgsConstructor
public class ZoneEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "zone_id")
    private Long zoneId;

    // FloorEntity 매핑이 완성되면 연관관계로 전환합니다.
    @Column(name = "floor_id", nullable = false)
    private Long floorId;

    @Column(name = "zone_name", nullable = false, length = 10)
    private String zoneName;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "description", length = 100)
    private String description;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

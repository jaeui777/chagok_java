package com.example.chagok.parking_seat.entity;

import com.example.chagok.parking_zone.entity.ZoneEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "parking_seat", uniqueConstraints = {
        @UniqueConstraint(name = "uk_parking_seat_zone_no", columnNames = {"zone_id", "seat_no"})
})
@Getter
@Setter
@NoArgsConstructor
public class SeatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "seat_id")
    private Long seatId;    // PK

    @ManyToOne(fetch = FetchType.LAZY, optional = false)    
    @JoinColumn(name = "zone_id", nullable = false)
    private ZoneEntity zone;    // FK

    @Column(name = "seat_no", nullable = false, length = 10)
    private String seatNo;

    @Column(name = "seat_type", nullable = false, length = 20)
    private String seatType = "NORMAL";

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "occupancy_status", nullable = false, length = 20)
    private String occupancyStatus = "UNKNOWN";

    @Column(name = "last_detected_at")
    private LocalDateTime lastDetectedAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

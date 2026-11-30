package com.example.chagok.parking_floor.entity;

import com.example.chagok.BaseTime;
import com.example.chagok.branch.entity.BranchEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "parking_floor", uniqueConstraints = @UniqueConstraint(name = "uk_floor_branch_name", columnNames = {
        "branch_id", "floor_name" }))
public class FloorEntity extends BaseTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "floor_id")
    private Long floorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private BranchEntity branch;

    @Column(name = "floor_name", nullable = false, length = 10)
    private String floorName;

    @Column(name = "floor_order", nullable = false)
    private Integer floorOrder; // B2 = -2, B1 = -1, 1F = 1

    @Enumerated(EnumType.STRING)
    @Column(name = "floor_type", nullable = false, length = 20)
    private FloorType floorType;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "description", length = 100)
    private String description;
}
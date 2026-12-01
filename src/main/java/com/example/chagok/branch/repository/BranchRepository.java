package com.example.chagok.branch.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chagok.branch.model.entity.BranchEntity;

// JpaRepository<엔티티, PK 타입>
public interface BranchRepository extends JpaRepository<BranchEntity, Long> {

}

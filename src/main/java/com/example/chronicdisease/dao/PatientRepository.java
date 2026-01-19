package com.example.chronicdisease.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface PatientRepository extends JpaRepository<PatientRecord, Long> {
    Optional<PatientRecord> findByUserId(Long userId);
    List<PatientRecord> findByUser_Role(String role);
    Page<PatientRecord> findByNameContaining(String name, Pageable pageable);
    Page<PatientRecord> findByContactInfoContaining(String contactInfo, Pageable pageable);
}


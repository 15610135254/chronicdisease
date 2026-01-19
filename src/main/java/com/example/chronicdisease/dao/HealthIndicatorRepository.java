package com.example.chronicdisease.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface HealthIndicatorRepository extends JpaRepository<HealthIndicator, Long> {
    List<HealthIndicator> findByPatientIdOrderByRecordDateDesc(Long patientId);
    List<HealthIndicator> findByPatientIdAndRecordDateBetween(
            Long patientId,
            Date startDate,
            Date endDate
    );
    Optional<HealthIndicator> findTopByPatientIdOrderByRecordDateDesc(Long patientId);
    List<HealthIndicator> findByPatientIdOrderByRecordDateDesc(Long patientId, Pageable pageable);
}

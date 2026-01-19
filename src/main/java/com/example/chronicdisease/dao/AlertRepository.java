package com.example.chronicdisease.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<AlertRecord, Long> {
    List<AlertRecord> findByPatientIdOrderByAlertTimeDesc(Long patientId);
    List<AlertRecord> findByPatientIdAndIsHandledFalseOrderByAlertTimeDesc(Long patientId);
    Optional<AlertRecord> findTopByPatientIdAndRuleIdOrderByAlertTimeDesc(Long patientId, Long ruleId);
    List<AlertRecord> findAllByOrderByAlertTimeDesc();
}


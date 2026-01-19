package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.HealthIndicator;
import com.example.chronicdisease.dao.HealthIndicatorRepository;
import com.example.chronicdisease.dao.PatientRecord;
import com.example.chronicdisease.dao.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AlertScheduleJob {
    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private HealthIndicatorRepository healthIndicatorRepository;

    @Autowired
    private AlertRuleEngine alertRuleEngine;

    @Scheduled(fixedRate = 3600000)
    public void evaluateLatestIndicators() {
        for (PatientRecord patient : patientRepository.findAll()) {
            HealthIndicator indicator = healthIndicatorRepository
                    .findTopByPatientIdOrderByRecordDateDesc(patient.getId())
                    .orElse(null);
            if (indicator != null) {
                alertRuleEngine.evaluateForPatient(patient.getId(), indicator);
            }
        }
    }
}

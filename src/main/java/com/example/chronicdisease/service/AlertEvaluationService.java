package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.HealthIndicator;
import com.example.chronicdisease.dao.HealthIndicatorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AlertEvaluationService {
    @Autowired
    private HealthIndicatorRepository healthIndicatorRepository;

    @Autowired
    private AlertRuleEngine alertRuleEngine;

    public boolean evaluateLatest(Long patientId) {
        HealthIndicator indicator = healthIndicatorRepository
                .findTopByPatientIdOrderByRecordDateDesc(patientId)
                .orElse(null);
        if (indicator == null) {
            return false;
        }
        alertRuleEngine.evaluateForPatient(patientId, indicator);
        return true;
    }
}

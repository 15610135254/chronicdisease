package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.AlertRecord;
import com.example.chronicdisease.dao.AlertRepository;
import com.example.chronicdisease.dao.AlertRule;
import com.example.chronicdisease.dao.AlertRuleRepository;
import com.example.chronicdisease.dao.HealthIndicator;
import com.example.chronicdisease.dao.HealthIndicatorRepository;
import com.example.chronicdisease.dao.PatientRecord;
import com.example.chronicdisease.dao.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class AlertRuleEngine {
    @Autowired
    private AlertRuleRepository alertRuleRepository;

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private HealthIndicatorRepository healthIndicatorRepository;

    public void evaluateForPatient(Long patientId, HealthIndicator indicator) {
        List<AlertRule> rules = alertRuleRepository.findByEnabledTrue();
        for (AlertRule rule : rules) {
            if (!matches(indicator, rule)) {
                continue;
            }
            if (!checkContinuousViolation(patientId, rule)) {
                continue;
            }
            if (isInSilentPeriod(patientId, rule)) {
                continue;
            }
            createAlert(patientId, rule, indicator);
        }
    }

    private boolean checkContinuousViolation(Long patientId, AlertRule rule) {
        Integer count = rule.getContinuousCount();
        if (count == null || count <= 1) {
            return true; // 无需连续检测，当前已匹配即可触发
        }
        List<HealthIndicator> recentIndicators = healthIndicatorRepository
                .findByPatientIdOrderByRecordDateDesc(patientId, PageRequest.of(0, count));
        if (recentIndicators.size() < count) {
            return false; // 记录不足，无法判定连续异常
        }
        for (HealthIndicator ind : recentIndicators) {
            if (!matches(ind, rule)) {
                return false; // 其中一条不违反规则，不算连续异常
            }
        }
        return true; // 最近 N 条全部违反规则
    }

    private boolean matches(HealthIndicator indicator, AlertRule rule) {
        Double value = getMetricValue(indicator, rule.getMetric());
        if (value == null || rule.getThreshold() == null) {
            return false;
        }
        String op = rule.getOperator();
        if ("GT".equalsIgnoreCase(op)) {
            return value > rule.getThreshold();
        }
        if ("GTE".equalsIgnoreCase(op)) {
            return value >= rule.getThreshold();
        }
        if ("LT".equalsIgnoreCase(op)) {
            return value < rule.getThreshold();
        }
        if ("LTE".equalsIgnoreCase(op)) {
            return value <= rule.getThreshold();
        }
        return false;
    }

    private Double getMetricValue(HealthIndicator indicator, String metric) {
        if (metric == null) {
            return null;
        }
        switch (metric) {
            case "BLOOD_SUGAR":
                return indicator.getBloodSugar();
            case "SYSTOLIC_PRESSURE":
                return indicator.getSystolicPressure();
            case "DIASTOLIC_PRESSURE":
                return indicator.getDiastolicPressure();
            case "WEIGHT":
                return indicator.getWeight();
            default:
                return null;
        }
    }

    private boolean isInSilentPeriod(Long patientId, AlertRule rule) {
        if (rule.getSilentHours() == null || rule.getSilentHours() <= 0) {
            return false;
        }
        Optional<AlertRecord> latest = alertRepository
                .findTopByPatientIdAndRuleIdOrderByAlertTimeDesc(patientId, rule.getId());
        if (latest.isEmpty()) {
            return false;
        }
        long diffMs = new Date().getTime() - latest.get().getAlertTime().getTime();
        long silentMs = rule.getSilentHours() * 3600L * 1000L;
        return diffMs < silentMs;
    }

    private void createAlert(Long patientId, AlertRule rule, HealthIndicator indicator) {
        PatientRecord patient = patientRepository.findById(patientId).orElse(null);
        if (patient == null) {
            return;
        }
        AlertRecord alert = new AlertRecord();
        alert.setPatient(patient);
        alert.setAlertType(rule.getName());
        alert.setAlertTime(new Date());
        alert.setIsHandled(false);
        alert.setStatus("OPEN");
        alert.setLevel(rule.getLevel());
        alert.setRuleId(rule.getId());
        alert.setAlertMessage(buildMessage(rule, indicator));
        alertRepository.save(alert);
    }

    private String buildMessage(AlertRule rule, HealthIndicator indicator) {
        String template = rule.getMessageTemplate();
        Double value = getMetricValue(indicator, rule.getMetric());
        if (template == null || template.isEmpty()) {
            return rule.getName() + " 指标异常：" + value;
        }
        return template.replace("{value}", value == null ? "N/A" : String.valueOf(value));
    }
}

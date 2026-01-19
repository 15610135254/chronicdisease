package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.PageRequest;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AlertRuleEngineTest {

    @Mock
    private AlertRuleRepository alertRuleRepository;

    @Mock
    private AlertRepository alertRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private HealthIndicatorRepository healthIndicatorRepository;

    @InjectMocks
    private AlertRuleEngine alertRuleEngine;

    private AlertRule singleViolationRule;
    private AlertRule continuousViolationRule;
    private PatientRecord patient;

    @BeforeEach
    void setUp() {
        patient = new PatientRecord();
        patient.setId(1L);
        patient.setName("测试患者");

        singleViolationRule = new AlertRule();
        singleViolationRule.setId(1L);
        singleViolationRule.setName("高血糖");
        singleViolationRule.setMetric("BLOOD_SUGAR");
        singleViolationRule.setOperator("GTE");
        singleViolationRule.setThreshold(11.1);
        singleViolationRule.setContinuousCount(1);
        singleViolationRule.setEnabled(true);
        singleViolationRule.setLevel("HIGH");

        continuousViolationRule = new AlertRule();
        continuousViolationRule.setId(2L);
        continuousViolationRule.setName("持续高血压");
        continuousViolationRule.setMetric("SYSTOLIC_PRESSURE");
        continuousViolationRule.setOperator("GTE");
        continuousViolationRule.setThreshold(140.0);
        continuousViolationRule.setContinuousCount(3);
        continuousViolationRule.setEnabled(true);
        continuousViolationRule.setLevel("MEDIUM");
    }

    @Test
    void testSingleViolation_ShouldTriggerAlert() {
        // 单次异常即触发预警
        HealthIndicator highBloodSugar = createIndicator(12.0, 120.0, 80.0, 70.0);

        when(alertRuleRepository.findByEnabledTrue()).thenReturn(List.of(singleViolationRule));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(alertRepository.findTopByPatientIdAndRuleIdOrderByAlertTimeDesc(anyLong(), anyLong()))
                .thenReturn(Optional.empty());

        alertRuleEngine.evaluateForPatient(1L, highBloodSugar);

        verify(alertRepository, times(1)).save(any(AlertRecord.class));
    }

    @Test
    void testContinuousViolation_NotEnoughRecords_ShouldNotTrigger() {
        // 连续异常规则，但记录不足，不应触发
        HealthIndicator highPressure = createIndicator(8.0, 150.0, 90.0, 70.0);

        when(alertRuleRepository.findByEnabledTrue()).thenReturn(List.of(continuousViolationRule));
        when(healthIndicatorRepository.findByPatientIdOrderByRecordDateDesc(eq(1L), any(PageRequest.class)))
                .thenReturn(List.of(highPressure, highPressure)); // 只有2条，需要3条

        alertRuleEngine.evaluateForPatient(1L, highPressure);

        verify(alertRepository, never()).save(any(AlertRecord.class));
    }

    @Test
    void testContinuousViolation_AllViolate_ShouldTrigger() {
        // 连续3次都超过阈值，应该触发预警
        HealthIndicator highPressure1 = createIndicator(8.0, 150.0, 90.0, 70.0);
        HealthIndicator highPressure2 = createIndicator(8.0, 145.0, 88.0, 70.0);
        HealthIndicator highPressure3 = createIndicator(8.0, 142.0, 85.0, 70.0);

        when(alertRuleRepository.findByEnabledTrue()).thenReturn(List.of(continuousViolationRule));
        when(healthIndicatorRepository.findByPatientIdOrderByRecordDateDesc(eq(1L), any(PageRequest.class)))
                .thenReturn(Arrays.asList(highPressure1, highPressure2, highPressure3));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(alertRepository.findTopByPatientIdAndRuleIdOrderByAlertTimeDesc(anyLong(), anyLong()))
                .thenReturn(Optional.empty());

        alertRuleEngine.evaluateForPatient(1L, highPressure1);

        verify(alertRepository, times(1)).save(any(AlertRecord.class));
    }

    @Test
    void testContinuousViolation_NotAllViolate_ShouldNotTrigger() {
        // 连续3次中有一次正常，不应触发
        HealthIndicator highPressure = createIndicator(8.0, 150.0, 90.0, 70.0);
        HealthIndicator normalPressure = createIndicator(8.0, 120.0, 80.0, 70.0); // 正常
        HealthIndicator highPressure2 = createIndicator(8.0, 145.0, 88.0, 70.0);

        when(alertRuleRepository.findByEnabledTrue()).thenReturn(List.of(continuousViolationRule));
        when(healthIndicatorRepository.findByPatientIdOrderByRecordDateDesc(eq(1L), any(PageRequest.class)))
                .thenReturn(Arrays.asList(highPressure, normalPressure, highPressure2));

        alertRuleEngine.evaluateForPatient(1L, highPressure);

        verify(alertRepository, never()).save(any(AlertRecord.class));
    }

    private HealthIndicator createIndicator(Double bloodSugar, Double systolic, Double diastolic, Double weight) {
        HealthIndicator indicator = new HealthIndicator();
        indicator.setPatient(patient);
        indicator.setBloodSugar(bloodSugar);
        indicator.setSystolicPressure(systolic);
        indicator.setDiastolicPressure(diastolic);
        indicator.setWeight(weight);
        indicator.setRecordDate(new Date());
        return indicator;
    }
}

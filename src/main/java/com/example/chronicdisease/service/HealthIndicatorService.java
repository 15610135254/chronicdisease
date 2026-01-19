package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.HealthIndicator;
import com.example.chronicdisease.dao.HealthIndicatorRepository;
import com.example.chronicdisease.dao.PatientRecord;
import com.example.chronicdisease.dto.HealthIndicatorDTO;
import com.example.chronicdisease.service.AlertRuleEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HealthIndicatorService {
    @Autowired
    private HealthIndicatorRepository healthIndicatorRepository;

    @Autowired
    private AlertRuleEngine alertRuleEngine;

    public List<HealthIndicatorDTO> getHealthIndicatorsByPatientId(Long patientId) {
        List<HealthIndicator> indicators = healthIndicatorRepository.findByPatientIdOrderByRecordDateDesc(patientId);
        return indicators.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<HealthIndicatorDTO> getHealthIndicatorsByPatientIdAndDateRange(Long patientId, Date start, Date end) {
        List<HealthIndicator> indicators = healthIndicatorRepository
                .findByPatientIdAndRecordDateBetween(patientId, start, end);
        return indicators.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public HealthIndicatorDTO addHealthIndicator(Long patientId, HealthIndicatorDTO indicatorDTO) {
        HealthIndicator indicator = new HealthIndicator();
        indicator.setPatient(new PatientRecord(patientId));
        indicator.setBloodSugar(indicatorDTO.getBloodSugar());
        indicator.setSystolicPressure(indicatorDTO.getSystolicPressure());
        indicator.setDiastolicPressure(indicatorDTO.getDiastolicPressure());
        indicator.setWeight(indicatorDTO.getWeight());
        indicator.setHeartRate(indicatorDTO.getHeartRate());
        indicator.setRecordDate(indicatorDTO.getRecordDate());
        indicator.setNotes(indicatorDTO.getNotes());

        HealthIndicator savedIndicator = healthIndicatorRepository.save(indicator);
        alertRuleEngine.evaluateForPatient(patientId, savedIndicator);
        return convertToDTO(savedIndicator);
    }

    public HealthIndicatorDTO updateHealthIndicator(Long id, HealthIndicatorDTO indicatorDTO) {
        HealthIndicator indicator = healthIndicatorRepository.findById(id).orElse(null);
        if (indicator == null) {
            return null;
        }
        indicator.setBloodSugar(indicatorDTO.getBloodSugar());
        indicator.setSystolicPressure(indicatorDTO.getSystolicPressure());
        indicator.setDiastolicPressure(indicatorDTO.getDiastolicPressure());
        indicator.setWeight(indicatorDTO.getWeight());
        indicator.setHeartRate(indicatorDTO.getHeartRate());
        indicator.setRecordDate(indicatorDTO.getRecordDate() != null ? indicatorDTO.getRecordDate() : new Date());
        indicator.setNotes(indicatorDTO.getNotes());
        HealthIndicator saved = healthIndicatorRepository.save(indicator);
        return convertToDTO(saved);
    }

    public boolean deleteHealthIndicator(Long id) {
        if (!healthIndicatorRepository.existsById(id)) {
            return false;
        }
        healthIndicatorRepository.deleteById(id);
        return true;
    }

    private HealthIndicatorDTO convertToDTO(HealthIndicator indicator) {
        HealthIndicatorDTO dto = new HealthIndicatorDTO();
        dto.setId(indicator.getId());
        dto.setPatientId(indicator.getPatient().getId());
        dto.setBloodSugar(indicator.getBloodSugar());
        dto.setSystolicPressure(indicator.getSystolicPressure());
        dto.setDiastolicPressure(indicator.getDiastolicPressure());
        dto.setWeight(indicator.getWeight());
        dto.setHeartRate(indicator.getHeartRate());
        dto.setRecordDate(indicator.getRecordDate());
        dto.setNotes(indicator.getNotes());
        return dto;
    }
}


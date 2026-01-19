package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.AlertRule;
import com.example.chronicdisease.dao.AlertRuleRepository;
import com.example.chronicdisease.dto.AlertRuleDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlertRuleService {
    @Autowired
    private AlertRuleRepository alertRuleRepository;

    public List<AlertRuleDTO> listAll() {
        return alertRuleRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public AlertRuleDTO getById(Long id) {
        AlertRule rule = alertRuleRepository.findById(id).orElse(null);
        return convertToDTO(rule);
    }

    public AlertRuleDTO create(AlertRuleDTO dto) {
        AlertRule rule = new AlertRule();
        applyToEntity(dto, rule);
        AlertRule saved = alertRuleRepository.save(rule);
        return convertToDTO(saved);
    }

    public AlertRuleDTO update(Long id, AlertRuleDTO dto) {
        AlertRule rule = alertRuleRepository.findById(id).orElse(null);
        if (rule == null) {
            return null;
        }
        applyToEntity(dto, rule);
        AlertRule saved = alertRuleRepository.save(rule);
        return convertToDTO(saved);
    }

    public boolean delete(Long id) {
        if (!alertRuleRepository.existsById(id)) {
            return false;
        }
        alertRuleRepository.deleteById(id);
        return true;
    }

    private void applyToEntity(AlertRuleDTO dto, AlertRule rule) {
        rule.setName(dto.getName());
        rule.setMetric(dto.getMetric());
        rule.setOperator(dto.getOperator());
        rule.setThreshold(dto.getThreshold());
        rule.setContinuousCount(dto.getContinuousCount());
        rule.setSilentHours(dto.getSilentHours());
        rule.setLevel(dto.getLevel());
        rule.setMessageTemplate(dto.getMessageTemplate());
        rule.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : Boolean.TRUE);
    }

    private AlertRuleDTO convertToDTO(AlertRule rule) {
        if (rule == null) {
            return null;
        }
        AlertRuleDTO dto = new AlertRuleDTO();
        dto.setId(rule.getId());
        dto.setName(rule.getName());
        dto.setMetric(rule.getMetric());
        dto.setOperator(rule.getOperator());
        dto.setThreshold(rule.getThreshold());
        dto.setContinuousCount(rule.getContinuousCount());
        dto.setSilentHours(rule.getSilentHours());
        dto.setLevel(rule.getLevel());
        dto.setMessageTemplate(rule.getMessageTemplate());
        dto.setEnabled(rule.getEnabled());
        return dto;
    }
}

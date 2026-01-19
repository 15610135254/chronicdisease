package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.AlertRecord;
import com.example.chronicdisease.dao.AlertRepository;
import com.example.chronicdisease.dao.PatientRecord;
import com.example.chronicdisease.dao.PatientRepository;
import com.example.chronicdisease.dao.User;
import com.example.chronicdisease.dao.UserRepository;
import com.example.chronicdisease.dto.AlertDTO;
import com.example.chronicdisease.dto.FollowupTaskDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlertService {
    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FollowupTaskService followupTaskService;

    public List<AlertDTO> getAlertsByPatientId(Long patientId) {
        List<AlertRecord> alerts = alertRepository.findByPatientIdOrderByAlertTimeDesc(patientId);
        return alerts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AlertDTO> getUnreadAlertsByPatientId(Long patientId) {
        List<AlertRecord> alerts = alertRepository.findByPatientIdAndIsHandledFalseOrderByAlertTimeDesc(patientId);
        return alerts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AlertDTO> getAllAlerts() {
        return alertRepository.findAllByOrderByAlertTimeDesc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public AlertDTO createAlert(AlertDTO alertDTO) {
        AlertRecord alert = new AlertRecord();
        PatientRecord patient = patientRepository.findById(alertDTO.getPatientId()).orElse(null);
        if (patient == null) {
            return null;
        }
        alert.setPatient(patient);
        alert.setAlertType(alertDTO.getAlertType());
        alert.setAlertMessage(alertDTO.getAlertMessage());
        alert.setAlertTime(new Date());
        alert.setIsHandled(false);
        alert.setStatus("OPEN");
        alert.setLevel(alertDTO.getLevel());
        alert.setRuleId(alertDTO.getRuleId());

        AlertRecord savedAlert = alertRepository.save(alert);
        return convertToDTO(savedAlert);
    }

    public AlertDTO handleAlert(Long id, String handler) {
        AlertRecord alert = alertRepository.findById(id).orElse(null);
        if (alert == null) {
            return null;
        }

        alert.setIsHandled(true);
        alert.setHandleTime(new Date());
        alert.setHandler(handler);
        alert.setStatus("HANDLED");

        AlertRecord handledAlert = alertRepository.save(alert);
        return convertToDTO(handledAlert);
    }

    public AlertDTO closeAlert(Long id, String handler, String handleResult) {
        return closeAlert(id, handler, handleResult, false, null, null);
    }

    public AlertDTO closeAlert(Long id, String handler, String handleResult,
                               boolean createFollowup, String followupContent, Long doctorId) {
        AlertRecord alert = alertRepository.findById(id).orElse(null);
        if (alert == null) {
            return null;
        }
        alert.setIsHandled(true);
        alert.setHandleTime(new Date());
        alert.setHandler(handler);
        alert.setHandleResult(handleResult);
        alert.setStatus("CLOSED");
        AlertRecord closed = alertRepository.save(alert);

        if (createFollowup && alert.getPatient() != null) {
            FollowupTaskDTO followupDTO = new FollowupTaskDTO();
            followupDTO.setPatientId(alert.getPatient().getId());
            followupDTO.setContent(followupContent != null ? followupContent
                    : "预警跟进随访：" + alert.getAlertType());
            followupDTO.setDueTime(new Date(System.currentTimeMillis() + 7 * 24 * 3600 * 1000L)); // 默认7天后
            if (doctorId != null) {
                followupDTO.setDoctorId(doctorId);
            } else {
                User doctor = userRepository.findByUsername(handler).orElse(null);
                if (doctor != null) {
                    followupDTO.setDoctorId(doctor.getId());
                }
            }
            followupTaskService.create(followupDTO);
        }

        return convertToDTO(closed);
    }

    private AlertDTO convertToDTO(AlertRecord alert) {
        AlertDTO dto = new AlertDTO();
        dto.setId(alert.getId());
        dto.setPatientId(alert.getPatient().getId());
        dto.setAlertType(alert.getAlertType());
        dto.setAlertMessage(alert.getAlertMessage());
        dto.setAlertTime(alert.getAlertTime());
        dto.setIsHandled(alert.getIsHandled());
        dto.setHandleTime(alert.getHandleTime());
        dto.setHandler(alert.getHandler());
        dto.setLevel(alert.getLevel());
        dto.setStatus(alert.getStatus());
        dto.setRuleId(alert.getRuleId());
        dto.setHandleResult(alert.getHandleResult());
        if (alert.getPatient() != null) {
            dto.setPatientName(alert.getPatient().getName());
        }
        return dto;
    }
}

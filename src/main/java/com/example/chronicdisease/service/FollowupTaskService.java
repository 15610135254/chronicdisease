package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.FollowupTask;
import com.example.chronicdisease.dao.FollowupTaskRepository;
import com.example.chronicdisease.dao.PatientRecord;
import com.example.chronicdisease.dao.PatientRepository;
import com.example.chronicdisease.dao.User;
import com.example.chronicdisease.dao.UserRepository;
import com.example.chronicdisease.dto.FollowupTaskDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FollowupTaskService {
    @Autowired
    private FollowupTaskRepository followupTaskRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    public List<FollowupTaskDTO> getByPatientId(Long patientId) {
        return followupTaskRepository.findByPatientIdOrderByDueTimeDesc(patientId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FollowupTaskDTO> getByUserId(Long userId) {
        PatientRecord patient = patientRepository.findByUserId(userId).orElse(null);
        if (patient == null) {
            return List.of();
        }
        return getByPatientId(patient.getId());
    }

    public List<FollowupTaskDTO> getByDoctorId(Long doctorId) {
        return followupTaskRepository.findByDoctorIdOrderByDueTimeDesc(doctorId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public FollowupTaskDTO create(FollowupTaskDTO dto) {
        FollowupTask task = new FollowupTask();
        applyToEntity(dto, task);
        task.setCreateTime(new Date());
        task.setStatus("PENDING");
        FollowupTask saved = followupTaskRepository.save(task);
        return convertToDTO(saved);
    }

    public FollowupTaskDTO update(Long id, FollowupTaskDTO dto) {
        FollowupTask task = followupTaskRepository.findById(id).orElse(null);
        if (task == null) {
            return null;
        }
        applyToEntity(dto, task);
        FollowupTask saved = followupTaskRepository.save(task);
        return convertToDTO(saved);
    }

    public FollowupTaskDTO complete(Long id, String feedback) {
        FollowupTask task = followupTaskRepository.findById(id).orElse(null);
        if (task == null) {
            return null;
        }
        task.setStatus("COMPLETED");
        task.setFeedback(feedback);
        task.setCompleteTime(new Date());
        FollowupTask saved = followupTaskRepository.save(task);
        return convertToDTO(saved);
    }

    public boolean delete(Long id) {
        if (!followupTaskRepository.existsById(id)) {
            return false;
        }
        followupTaskRepository.deleteById(id);
        return true;
    }

    private void applyToEntity(FollowupTaskDTO dto, FollowupTask task) {
        if (dto.getPatientId() != null) {
            PatientRecord patient = patientRepository.findById(dto.getPatientId()).orElse(null);
            task.setPatient(patient);
        }
        if (dto.getDoctorId() != null) {
            User doctor = userRepository.findById(dto.getDoctorId()).orElse(null);
            task.setDoctor(doctor);
        }
        task.setDueTime(dto.getDueTime());
        task.setContent(dto.getContent());
        if (dto.getStatus() != null) {
            task.setStatus(dto.getStatus());
        }
    }

    private FollowupTaskDTO convertToDTO(FollowupTask task) {
        if (task == null) {
            return null;
        }
        FollowupTaskDTO dto = new FollowupTaskDTO();
        dto.setId(task.getId());
        if (task.getPatient() != null) {
            dto.setPatientId(task.getPatient().getId());
        }
        if (task.getDoctor() != null) {
            dto.setDoctorId(task.getDoctor().getId());
        }
        dto.setDueTime(task.getDueTime());
        dto.setStatus(task.getStatus());
        dto.setContent(task.getContent());
        dto.setFeedback(task.getFeedback());
        dto.setCreateTime(task.getCreateTime());
        dto.setCompleteTime(task.getCompleteTime());
        return dto;
    }
}

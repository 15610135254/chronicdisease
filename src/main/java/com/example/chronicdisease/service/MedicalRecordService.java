package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.MedicalRecord;
import com.example.chronicdisease.dao.MedicalRecordRepository;
import com.example.chronicdisease.dao.PatientRecord;
import com.example.chronicdisease.dao.PatientRepository;
import com.example.chronicdisease.dao.User;
import com.example.chronicdisease.dao.UserRepository;
import com.example.chronicdisease.dto.MedicalRecordDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicalRecordService {
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    public List<MedicalRecordDTO> getByPatientId(Long patientId) {
        return medicalRecordRepository.findByPatientIdOrderByRecordTimeDesc(patientId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public MedicalRecordDTO create(MedicalRecordDTO dto) {
        MedicalRecord record = new MedicalRecord();
        applyToEntity(dto, record);
        MedicalRecord saved = medicalRecordRepository.save(record);
        return convertToDTO(saved);
    }

    public MedicalRecordDTO update(Long id, MedicalRecordDTO dto) {
        MedicalRecord record = medicalRecordRepository.findById(id).orElse(null);
        if (record == null) {
            return null;
        }
        applyToEntity(dto, record);
        MedicalRecord saved = medicalRecordRepository.save(record);
        return convertToDTO(saved);
    }

    public boolean delete(Long id) {
        if (!medicalRecordRepository.existsById(id)) {
            return false;
        }
        medicalRecordRepository.deleteById(id);
        return true;
    }

    private void applyToEntity(MedicalRecordDTO dto, MedicalRecord record) {
        if (dto.getPatientId() != null) {
            PatientRecord patient = patientRepository.findById(dto.getPatientId()).orElse(null);
            record.setPatient(patient);
        }
        if (dto.getDoctorId() != null) {
            User doctor = userRepository.findById(dto.getDoctorId()).orElse(null);
            record.setDoctor(doctor);
        }
        record.setDiagnosis(dto.getDiagnosis());
        record.setTreatmentPlan(dto.getTreatmentPlan());
        record.setMedication(dto.getMedication());
        record.setRecordTime(dto.getRecordTime());
        record.setNotes(dto.getNotes());
    }

    private MedicalRecordDTO convertToDTO(MedicalRecord record) {
        if (record == null) {
            return null;
        }
        MedicalRecordDTO dto = new MedicalRecordDTO();
        dto.setId(record.getId());
        if (record.getPatient() != null) {
            dto.setPatientId(record.getPatient().getId());
        }
        if (record.getDoctor() != null) {
            dto.setDoctorId(record.getDoctor().getId());
        }
        dto.setDiagnosis(record.getDiagnosis());
        dto.setTreatmentPlan(record.getTreatmentPlan());
        dto.setMedication(record.getMedication());
        dto.setRecordTime(record.getRecordTime());
        dto.setNotes(record.getNotes());
        return dto;
    }
}

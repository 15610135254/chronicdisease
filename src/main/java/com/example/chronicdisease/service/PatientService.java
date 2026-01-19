package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.DoctorPatient;
import com.example.chronicdisease.dao.DoctorPatientRepository;
import com.example.chronicdisease.dao.PatientRecord;
import com.example.chronicdisease.dao.PatientRepository;
import com.example.chronicdisease.dao.User;
import com.example.chronicdisease.dao.UserRepository;
import com.example.chronicdisease.dto.PatientDTO;
import com.example.chronicdisease.dto.PagedResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PatientService {
    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorPatientRepository doctorPatientRepository;

    public PatientDTO getPatientById(Long id) {
        PatientRecord patient = patientRepository.findById(id).orElse(null);
        return convertToDTO(patient);
    }

    public PatientDTO getPatientByUserId(Long userId) {
        PatientRecord patient = patientRepository.findByUserId(userId).orElse(null);
        return convertToDTO(patient);
    }

    public PagedResult<PatientDTO> listPatients(String name, String contact, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<PatientRecord> result;
        if (name != null && !name.isEmpty()) {
            result = patientRepository.findByNameContaining(name, pageRequest);
        } else if (contact != null && !contact.isEmpty()) {
            result = patientRepository.findByContactInfoContaining(contact, pageRequest);
        } else {
            result = patientRepository.findAll(pageRequest);
        }
        List<PatientDTO> items = result.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PagedResult<>(items, result.getTotalElements(), page, size);
    }

    public PagedResult<PatientDTO> listPatientsForDoctor(Long doctorId, String name, String contact, int page, int size) {
        List<PatientRecord> patients = doctorPatientRepository.findByDoctorId(doctorId).stream()
                .map(mapping -> mapping.getPatient())
                .collect(Collectors.toList());
        List<PatientRecord> filtered = patients;
        if (name != null && !name.isEmpty()) {
            filtered = filtered.stream()
                    .filter(p -> p.getName() != null && p.getName().contains(name))
                    .collect(Collectors.toList());
        } else if (contact != null && !contact.isEmpty()) {
            filtered = filtered.stream()
                    .filter(p -> p.getContactInfo() != null && p.getContactInfo().contains(contact))
                    .collect(Collectors.toList());
        }
        int from = Math.min(page * size, filtered.size());
        int to = Math.min(from + size, filtered.size());
        List<PatientDTO> items = filtered.subList(from, to).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PagedResult<>(items, filtered.size(), page, size);
    }

    public PatientDTO createPatient(PatientDTO patientDTO) {
        PatientRecord patient = new PatientRecord();
        patient.setName(patientDTO.getName());
        patient.setGender(patientDTO.getGender());
        patient.setBirthDate(patientDTO.getBirthDate());
        patient.setMedicalHistory(patientDTO.getMedicalHistory());
        patient.setContactInfo(patientDTO.getContactInfo());
        patient.setCreateTime(new Date());
        if (patientDTO.getUserId() != null) {
            userRepository.findById(patientDTO.getUserId()).ifPresent(patient::setUser);
        }

        PatientRecord savedPatient = patientRepository.save(patient);
        return convertToDTO(savedPatient);
    }

    public PatientDTO updatePatient(Long id, PatientDTO patientDTO) {
        PatientRecord patient = patientRepository.findById(id).orElse(null);
        if (patient == null) {
            return null;
        }

        patient.setName(patientDTO.getName());
        patient.setGender(patientDTO.getGender());
        patient.setBirthDate(patientDTO.getBirthDate());
        patient.setMedicalHistory(patientDTO.getMedicalHistory());
        patient.setContactInfo(patientDTO.getContactInfo());

        PatientRecord updatedPatient = patientRepository.save(patient);
        return convertToDTO(updatedPatient);
    }

    public boolean deletePatient(Long id) {
        if (!patientRepository.existsById(id)) {
            return false;
        }
        patientRepository.deleteById(id);
        return true;
    }

    public PatientDTO bindUser(Long patientId, Long userId) {
        PatientRecord patient = patientRepository.findById(patientId).orElse(null);
        User user = userRepository.findById(userId).orElse(null);
        if (patient == null || user == null) {
            return null;
        }
        patient.setUser(user);
        PatientRecord saved = patientRepository.save(patient);
        return convertToDTO(saved);
    }

    public boolean assignDoctor(Long patientId, Long doctorId) {
        PatientRecord patient = patientRepository.findById(patientId).orElse(null);
        User doctor = userRepository.findById(doctorId).orElse(null);
        if (patient == null || doctor == null) {
            return false;
        }
        if (doctorPatientRepository.findByDoctorIdAndPatientId(doctorId, patientId).isPresent()) {
            return true;
        }
        DoctorPatient mapping = new DoctorPatient();
        mapping.setDoctor(doctor);
        mapping.setPatient(patient);
        mapping.setCreateTime(new Date());
        doctorPatientRepository.save(mapping);
        return true;
    }

    private PatientDTO convertToDTO(PatientRecord patient) {
        if (patient == null) {
            return null;
        }
        PatientDTO dto = new PatientDTO();
        dto.setId(patient.getId());
        dto.setName(patient.getName());
        dto.setGender(patient.getGender());
        dto.setBirthDate(patient.getBirthDate());
        dto.setMedicalHistory(patient.getMedicalHistory());
        dto.setContactInfo(patient.getContactInfo());
        if (patient.getUser() != null) {
            dto.setUserId(patient.getUser().getId());
        }
        return dto;
    }
}

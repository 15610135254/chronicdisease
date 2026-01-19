package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.DoctorPatientRepository;
import com.example.chronicdisease.dao.HealthIndicator;
import com.example.chronicdisease.dao.HealthIndicatorRepository;
import com.example.chronicdisease.dao.MedicalRecord;
import com.example.chronicdisease.dao.MedicalRecordRepository;
import com.example.chronicdisease.dao.Appointment;
import com.example.chronicdisease.dao.AppointmentRepository;
import com.example.chronicdisease.dao.FollowupTask;
import com.example.chronicdisease.dao.FollowupTaskRepository;
import com.example.chronicdisease.dao.AlertRecord;
import com.example.chronicdisease.dao.AlertRepository;
import com.example.chronicdisease.dao.PatientRepository;
import com.example.chronicdisease.dao.PatientRecord;
import com.example.chronicdisease.security.SecurityUtil;
import com.example.chronicdisease.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AccessControlService {
    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorPatientRepository doctorPatientRepository;

    @Autowired
    private HealthIndicatorRepository healthIndicatorRepository;

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private FollowupTaskRepository followupTaskRepository;

    @Autowired
    private AlertRepository alertRepository;

    public boolean canAccessPatient(Long patientId) {
        UserPrincipal principal = SecurityUtil.getCurrentUser();
        if (principal == null) {
            return false;
        }
        String role = principal.getRole();
        if ("ADMIN".equals(role)) {
            return true;
        }
        if ("PATIENT".equals(role)) {
            PatientRecord patient = patientRepository.findById(patientId).orElse(null);
            return patient != null && patient.getUser() != null
                    && patient.getUser().getId().equals(principal.getId());
        }
        if ("DOCTOR".equals(role) || "NURSE".equals(role)) {
            return doctorPatientRepository.findByDoctorIdAndPatientId(principal.getId(), patientId).isPresent();
        }
        return false;
    }

    public boolean canAccessIndicator(Long indicatorId) {
        HealthIndicator indicator = healthIndicatorRepository.findById(indicatorId).orElse(null);
        if (indicator == null || indicator.getPatient() == null) {
            return false;
        }
        return canAccessPatient(indicator.getPatient().getId());
    }

    public boolean canAccessMedicalRecord(Long recordId) {
        MedicalRecord record = medicalRecordRepository.findById(recordId).orElse(null);
        if (record == null || record.getPatient() == null) {
            return false;
        }
        return canAccessPatient(record.getPatient().getId());
    }

    public boolean canAccessAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null || appointment.getPatient() == null) {
            return false;
        }
        return canAccessPatient(appointment.getPatient().getId());
    }

    public boolean canAccessFollowup(Long followupId) {
        FollowupTask task = followupTaskRepository.findById(followupId).orElse(null);
        if (task == null || task.getPatient() == null) {
            return false;
        }
        return canAccessPatient(task.getPatient().getId());
    }

    public boolean canAccessAlert(Long alertId) {
        AlertRecord alert = alertRepository.findById(alertId).orElse(null);
        if (alert == null || alert.getPatient() == null) {
            return false;
        }
        return canAccessPatient(alert.getPatient().getId());
    }
}

package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.Appointment;
import com.example.chronicdisease.dao.AppointmentRepository;
import com.example.chronicdisease.dao.DoctorSchedule;
import com.example.chronicdisease.dao.DoctorScheduleRepository;
import com.example.chronicdisease.dao.PatientRecord;
import com.example.chronicdisease.dao.PatientRepository;
import com.example.chronicdisease.dao.User;
import com.example.chronicdisease.dao.UserRepository;
import com.example.chronicdisease.dto.AppointmentDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentService {
    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorScheduleRepository scheduleRepository;

    public List<AppointmentDTO> getByPatientId(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByAppointmentTimeDesc(patientId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AppointmentDTO> getByUserId(Long userId) {
        PatientRecord patient = patientRepository.findByUserId(userId).orElse(null);
        if (patient == null) {
            return List.of();
        }
        return getByPatientId(patient.getId());
    }

    public List<AppointmentDTO> getByDoctorId(Long doctorId) {
        return appointmentRepository.findByDoctorIdOrderByAppointmentTimeDesc(doctorId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public AppointmentDTO create(AppointmentDTO dto) {
        Appointment appointment = new Appointment();
        applyToEntity(dto, appointment);
        if (appointment.getSchedule() != null) {
            DoctorSchedule schedule = appointment.getSchedule();
            if (schedule.getAvailableSlots() == null || schedule.getAvailableSlots() <= 0) {
                return null;
            }
            schedule.setAvailableSlots(schedule.getAvailableSlots() - 1);
            scheduleRepository.save(schedule);
        }
        appointment.setStatus("PENDING");
        Appointment saved = appointmentRepository.save(appointment);
        return convertToDTO(saved);
    }

    public AppointmentDTO updateStatus(Long id, String status) {
        Appointment appointment = appointmentRepository.findById(id).orElse(null);
        if (appointment == null) {
            return null;
        }
        if ("CANCELLED".equalsIgnoreCase(status) && appointment.getSchedule() != null) {
            DoctorSchedule schedule = appointment.getSchedule();
            if (schedule.getAvailableSlots() != null) {
                schedule.setAvailableSlots(schedule.getAvailableSlots() + 1);
                scheduleRepository.save(schedule);
            }
        }
        appointment.setStatus(status);
        Appointment saved = appointmentRepository.save(appointment);
        return convertToDTO(saved);
    }

    public boolean delete(Long id) {
        if (!appointmentRepository.existsById(id)) {
            return false;
        }
        appointmentRepository.deleteById(id);
        return true;
    }

    private void applyToEntity(AppointmentDTO dto, Appointment appointment) {
        if (dto.getPatientId() != null) {
            PatientRecord patient = patientRepository.findById(dto.getPatientId()).orElse(null);
            appointment.setPatient(patient);
        }
        if (dto.getDoctorId() != null) {
            User doctor = userRepository.findById(dto.getDoctorId()).orElse(null);
            appointment.setDoctor(doctor);
        }
        if (dto.getScheduleId() != null) {
            DoctorSchedule schedule = scheduleRepository.findById(dto.getScheduleId()).orElse(null);
            appointment.setSchedule(schedule);
        }
        if (dto.getAppointmentTime() != null) {
            appointment.setAppointmentTime(dto.getAppointmentTime());
        } else if (appointment.getAppointmentTime() == null) {
            Date scheduleTime = buildScheduleTime(appointment.getSchedule());
            appointment.setAppointmentTime(scheduleTime != null ? scheduleTime : new Date());
        }
    }

    private Date buildScheduleTime(DoctorSchedule schedule) {
        if (schedule == null || schedule.getScheduleDate() == null) {
            return null;
        }
        String slot = schedule.getTimeSlot() == null ? "" : schedule.getTimeSlot().toUpperCase();
        int hour;
        switch (slot) {
            case "MORNING":
                hour = 9;
                break;
            case "AFTERNOON":
                hour = 14;
                break;
            case "EVENING":
                hour = 19;
                break;
            default:
                return schedule.getScheduleDate();
        }
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(schedule.getScheduleDate());
        cal.set(java.util.Calendar.HOUR_OF_DAY, hour);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private AppointmentDTO convertToDTO(Appointment appointment) {
        if (appointment == null) {
            return null;
        }
        AppointmentDTO dto = new AppointmentDTO();
        dto.setId(appointment.getId());
        if (appointment.getPatient() != null) {
            dto.setPatientId(appointment.getPatient().getId());
        }
        if (appointment.getDoctor() != null) {
            dto.setDoctorId(appointment.getDoctor().getId());
        }
        if (appointment.getSchedule() != null) {
            dto.setScheduleId(appointment.getSchedule().getId());
        }
        dto.setAppointmentTime(appointment.getAppointmentTime());
        dto.setStatus(appointment.getStatus());
        return dto;
    }
}

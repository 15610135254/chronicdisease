package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.DoctorSchedule;
import com.example.chronicdisease.dao.DoctorScheduleRepository;
import com.example.chronicdisease.dao.User;
import com.example.chronicdisease.dao.UserRepository;
import com.example.chronicdisease.dto.DoctorScheduleDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DoctorScheduleService {
    @Autowired
    private DoctorScheduleRepository doctorScheduleRepository;

    @Autowired
    private UserRepository userRepository;

    public List<DoctorScheduleDTO> getByDoctorId(Long doctorId) {
        return doctorScheduleRepository.findByDoctorIdOrderByScheduleDateAsc(doctorId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public DoctorScheduleDTO create(DoctorScheduleDTO dto) {
        DoctorSchedule schedule = new DoctorSchedule();
        applyToEntity(dto, schedule);
        DoctorSchedule saved = doctorScheduleRepository.save(schedule);
        return convertToDTO(saved);
    }

    public DoctorScheduleDTO update(Long id, DoctorScheduleDTO dto) {
        DoctorSchedule schedule = doctorScheduleRepository.findById(id).orElse(null);
        if (schedule == null) {
            return null;
        }
        applyToEntity(dto, schedule);
        DoctorSchedule saved = doctorScheduleRepository.save(schedule);
        return convertToDTO(saved);
    }

    public boolean delete(Long id) {
        if (!doctorScheduleRepository.existsById(id)) {
            return false;
        }
        doctorScheduleRepository.deleteById(id);
        return true;
    }

    private void applyToEntity(DoctorScheduleDTO dto, DoctorSchedule schedule) {
        if (dto.getDoctorId() != null) {
            User doctor = userRepository.findById(dto.getDoctorId()).orElse(null);
            schedule.setDoctor(doctor);
        }
        schedule.setScheduleDate(dto.getScheduleDate());
        schedule.setTimeSlot(dto.getTimeSlot());
        schedule.setTotalSlots(dto.getTotalSlots());
        if (dto.getAvailableSlots() != null) {
            schedule.setAvailableSlots(dto.getAvailableSlots());
        } else {
            schedule.setAvailableSlots(dto.getTotalSlots());
        }
    }

    private DoctorScheduleDTO convertToDTO(DoctorSchedule schedule) {
        if (schedule == null) {
            return null;
        }
        DoctorScheduleDTO dto = new DoctorScheduleDTO();
        dto.setId(schedule.getId());
        if (schedule.getDoctor() != null) {
            dto.setDoctorId(schedule.getDoctor().getId());
        }
        dto.setScheduleDate(schedule.getScheduleDate());
        dto.setTimeSlot(schedule.getTimeSlot());
        dto.setTotalSlots(schedule.getTotalSlots());
        dto.setAvailableSlots(schedule.getAvailableSlots());
        return dto;
    }
}

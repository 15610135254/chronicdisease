package com.example.chronicdisease.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorPatientRepository extends JpaRepository<DoctorPatient, Long> {
    List<DoctorPatient> findByDoctorId(Long doctorId);
    Optional<DoctorPatient> findByDoctorIdAndPatientId(Long doctorId, Long patientId);
}

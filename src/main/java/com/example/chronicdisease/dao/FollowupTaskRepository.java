package com.example.chronicdisease.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FollowupTaskRepository extends JpaRepository<FollowupTask, Long> {
    List<FollowupTask> findByPatientIdOrderByDueTimeDesc(Long patientId);
    List<FollowupTask> findByDoctorIdOrderByDueTimeDesc(Long doctorId);
}

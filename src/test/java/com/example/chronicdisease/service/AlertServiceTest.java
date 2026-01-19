package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.*;
import com.example.chronicdisease.dto.AlertDTO;
import com.example.chronicdisease.dto.FollowupTaskDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

    @Mock
    private AlertRepository alertRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FollowupTaskService followupTaskService;

    @InjectMocks
    private AlertService alertService;

    private AlertRecord testAlert;
    private PatientRecord testPatient;
    private User testDoctor;

    @BeforeEach
    void setUp() {
        testPatient = new PatientRecord();
        testPatient.setId(1L);
        testPatient.setName("测试患者");

        testDoctor = new User();
        testDoctor.setId(10L);
        testDoctor.setUsername("doctor1");

        testAlert = new AlertRecord();
        testAlert.setId(100L);
        testAlert.setPatient(testPatient);
        testAlert.setAlertType("高血糖");
        testAlert.setAlertMessage("血糖值异常");
        testAlert.setAlertTime(new Date());
        testAlert.setIsHandled(false);
        testAlert.setStatus("OPEN");
    }

    @Test
    void closeAlert_WithoutFollowup_ShouldNotCreateFollowup() {
        when(alertRepository.findById(100L)).thenReturn(Optional.of(testAlert));
        when(alertRepository.save(any(AlertRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        AlertDTO result = alertService.closeAlert(100L, "doctor1", "处理完成", false, null, null);

        assertNotNull(result);
        assertEquals("CLOSED", testAlert.getStatus());
        assertTrue(testAlert.getIsHandled());
        verify(followupTaskService, never()).create(any(FollowupTaskDTO.class));
    }

    @Test
    void closeAlert_WithFollowup_ShouldCreateFollowupTask() {
        when(alertRepository.findById(100L)).thenReturn(Optional.of(testAlert));
        when(alertRepository.save(any(AlertRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.findByUsername("doctor1")).thenReturn(Optional.of(testDoctor));
        when(followupTaskService.create(any(FollowupTaskDTO.class))).thenReturn(new FollowupTaskDTO());

        AlertDTO result = alertService.closeAlert(100L, "doctor1", "需要随访", true, "随访内容", null);

        assertNotNull(result);
        assertEquals("CLOSED", testAlert.getStatus());

        ArgumentCaptor<FollowupTaskDTO> captor = ArgumentCaptor.forClass(FollowupTaskDTO.class);
        verify(followupTaskService, times(1)).create(captor.capture());

        FollowupTaskDTO createdFollowup = captor.getValue();
        assertEquals(1L, createdFollowup.getPatientId());
        assertEquals("随访内容", createdFollowup.getContent());
        assertEquals(10L, createdFollowup.getDoctorId());
        assertNotNull(createdFollowup.getDueTime());
    }

    @Test
    void closeAlert_WithFollowupAndDoctorId_ShouldUseDoctorId() {
        when(alertRepository.findById(100L)).thenReturn(Optional.of(testAlert));
        when(alertRepository.save(any(AlertRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        when(followupTaskService.create(any(FollowupTaskDTO.class))).thenReturn(new FollowupTaskDTO());

        AlertDTO result = alertService.closeAlert(100L, "doctor1", "需要随访", true, null, 20L);

        assertNotNull(result);

        ArgumentCaptor<FollowupTaskDTO> captor = ArgumentCaptor.forClass(FollowupTaskDTO.class);
        verify(followupTaskService, times(1)).create(captor.capture());

        FollowupTaskDTO createdFollowup = captor.getValue();
        assertEquals(20L, createdFollowup.getDoctorId());
        assertTrue(createdFollowup.getContent().contains("高血糖")); // 使用默认内容
    }

    @Test
    void closeAlert_NonExistentAlert_ShouldReturnNull() {
        when(alertRepository.findById(999L)).thenReturn(Optional.empty());

        AlertDTO result = alertService.closeAlert(999L, "doctor1", "处理完成", false, null, null);

        assertNull(result);
        verify(alertRepository, never()).save(any());
        verify(followupTaskService, never()).create(any());
    }
}

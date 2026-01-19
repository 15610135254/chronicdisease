package com.example.chronicdisease.controller;

import com.example.chronicdisease.Response;
import com.example.chronicdisease.dto.AppointmentDTO;
import com.example.chronicdisease.security.SecurityUtil;
import com.example.chronicdisease.security.UserPrincipal;
import com.example.chronicdisease.service.AppointmentService;
import com.example.chronicdisease.service.AccessControlService;
import com.example.chronicdisease.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private AccessControlService accessControlService;

    @Autowired
    private PatientService patientService;

    @GetMapping("/patient/{patientId}")
    public Response<List<AppointmentDTO>> getByPatient(@PathVariable Long patientId) {
        if (!accessControlService.canAccessPatient(patientId)) {
            return Response.newFail("无权限访问");
        }
        return Response.newSuccess(appointmentService.getByPatientId(patientId));
    }

    @GetMapping("/me")
    public Response<List<AppointmentDTO>> getMyAppointments() {
        UserPrincipal principal = SecurityUtil.getCurrentUser();
        if (principal == null) {
            return Response.newFail("未登录");
        }
        if ("PATIENT".equals(principal.getRole())) {
            return Response.newSuccess(appointmentService.getByUserId(principal.getId()));
        }
        return Response.newSuccess(appointmentService.getByDoctorId(principal.getId()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','PATIENT')")
    public Response<AppointmentDTO> create(@RequestBody AppointmentDTO dto) {
        UserPrincipal principal = SecurityUtil.getCurrentUser();
        if (principal != null && "PATIENT".equals(principal.getRole())) {
            var patient = patientService.getPatientByUserId(principal.getId());
            Long patientId = patient != null ? patient.getId() : null;
            if (patientId == null) {
                return Response.newFail("未找到患者档案");
            }
            dto.setPatientId(patientId);
        }
        AppointmentDTO created = appointmentService.create(dto);
        if (created == null) {
            return Response.newFail("预约失败");
        }
        return Response.newSuccess(created);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Response<AppointmentDTO> updateStatus(@PathVariable Long id, @RequestParam String status) {
        if (!accessControlService.canAccessAppointment(id)) {
            return Response.newFail("无权限访问");
        }
        AppointmentDTO updated = appointmentService.updateStatus(id, status);
        if (updated == null) {
            return Response.newFail("预约不存在");
        }
        return Response.newSuccess(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Response<Boolean> delete(@PathVariable Long id) {
        if (!accessControlService.canAccessAppointment(id)) {
            return Response.newFail("无权限访问");
        }
        boolean deleted = appointmentService.delete(id);
        if (!deleted) {
            return Response.newFail("删除失败");
        }
        return Response.newSuccess(true);
    }
}

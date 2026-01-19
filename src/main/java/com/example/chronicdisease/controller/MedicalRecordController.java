package com.example.chronicdisease.controller;

import com.example.chronicdisease.Response;
import com.example.chronicdisease.dto.MedicalRecordDTO;
import com.example.chronicdisease.service.AccessControlService;
import com.example.chronicdisease.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {
    @Autowired
    private MedicalRecordService medicalRecordService;

    @Autowired
    private AccessControlService accessControlService;

    @GetMapping("/patient/{patientId}")
    public Response<List<MedicalRecordDTO>> getByPatient(@PathVariable Long patientId) {
        if (!accessControlService.canAccessPatient(patientId)) {
            return Response.newFail("无权限访问");
        }
        return Response.newSuccess(medicalRecordService.getByPatientId(patientId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<MedicalRecordDTO> create(@RequestBody MedicalRecordDTO dto) {
        MedicalRecordDTO created = medicalRecordService.create(dto);
        return Response.newSuccess(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<MedicalRecordDTO> update(@PathVariable Long id, @RequestBody MedicalRecordDTO dto) {
        if (!accessControlService.canAccessMedicalRecord(id)) {
            return Response.newFail("无权限访问");
        }
        MedicalRecordDTO updated = medicalRecordService.update(id, dto);
        if (updated == null) {
            return Response.newFail("病历不存在");
        }
        return Response.newSuccess(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<Boolean> delete(@PathVariable Long id) {
        if (!accessControlService.canAccessMedicalRecord(id)) {
            return Response.newFail("无权限访问");
        }
        boolean deleted = medicalRecordService.delete(id);
        if (!deleted) {
            return Response.newFail("删除失败");
        }
        return Response.newSuccess(true);
    }
}

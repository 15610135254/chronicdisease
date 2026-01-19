package com.example.chronicdisease.controller;

import com.example.chronicdisease.Response;
import com.example.chronicdisease.dto.PatientDTO;
import com.example.chronicdisease.dto.PagedResult;
import com.example.chronicdisease.security.SecurityUtil;
import com.example.chronicdisease.security.UserPrincipal;
import com.example.chronicdisease.service.AccessControlService;
import com.example.chronicdisease.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @Autowired
    private AccessControlService accessControlService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<PagedResult<PatientDTO>> listPatients(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String contact,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        UserPrincipal principal = SecurityUtil.getCurrentUser();
        if (principal != null && ("DOCTOR".equals(principal.getRole()) || "NURSE".equals(principal.getRole()))) {
            PagedResult<PatientDTO> result = patientService
                    .listPatientsForDoctor(principal.getId(), name, contact, page, size);
            return Response.newSuccess(result);
        }
        PagedResult<PatientDTO> result = patientService.listPatients(name, contact, page, size);
        return Response.newSuccess(result);
    }

    @GetMapping("/me")
    public Response<PatientDTO> getMyPatientRecord() {
        UserPrincipal principal = SecurityUtil.getCurrentUser();
        if (principal == null) {
            return Response.newFail("未登录");
        }
        PatientDTO dto = patientService.getPatientByUserId(principal.getId());
        if (dto == null) {
            return Response.newFail("患者不存在");
        }
        return Response.newSuccess(dto);
    }

    @GetMapping("/{id}")
    public Response<PatientDTO> getPatientById(@PathVariable Long id) {
        if (!accessControlService.canAccessPatient(id)) {
            return Response.newFail("无权限访问");
        }
        PatientDTO patientDTO = patientService.getPatientById(id);
        if (patientDTO != null) {
            return Response.newSuccess(patientDTO);
        }
        return Response.newFail("患者不存在");
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<PatientDTO> createPatient(@RequestBody PatientDTO patientDTO) {
        PatientDTO createdPatient = patientService.createPatient(patientDTO);
        if (createdPatient != null) {
            return Response.newSuccess(createdPatient);
        }
        return Response.newFail("创建失败");
    }

    @PutMapping("/{id}")
    public Response<PatientDTO> updatePatient(@PathVariable Long id, @RequestBody PatientDTO patientDTO) {
        if (!accessControlService.canAccessPatient(id)) {
            return Response.newFail("无权限访问");
        }
        PatientDTO updatedPatient = patientService.updatePatient(id, patientDTO);
        if (updatedPatient != null) {
            return Response.newSuccess(updatedPatient);
        }
        return Response.newFail("更新失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<Boolean> deletePatient(@PathVariable Long id) {
        if (!accessControlService.canAccessPatient(id)) {
            return Response.newFail("无权限访问");
        }
        boolean deleted = patientService.deletePatient(id);
        if (deleted) {
            return Response.newSuccess(true);
        }
        return Response.newFail("删除失败");
    }

    @PostMapping("/{id}/bind-user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Response<PatientDTO> bindUser(@PathVariable Long id, @PathVariable Long userId) {
        PatientDTO updated = patientService.bindUser(id, userId);
        if (updated == null) {
            return Response.newFail("绑定失败");
        }
        return Response.newSuccess(updated);
    }

    @PostMapping("/{id}/assign-doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Response<Boolean> assignDoctor(@PathVariable Long id, @PathVariable Long doctorId) {
        boolean assigned = patientService.assignDoctor(id, doctorId);
        if (!assigned) {
            return Response.newFail("分配失败");
        }
        return Response.newSuccess(true);
    }
}

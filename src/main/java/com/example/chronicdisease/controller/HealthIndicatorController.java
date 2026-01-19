package com.example.chronicdisease.controller;

import com.example.chronicdisease.Response;
import com.example.chronicdisease.dto.HealthIndicatorDTO;
import com.example.chronicdisease.service.AccessControlService;
import com.example.chronicdisease.service.HealthIndicatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/health-indicators")
public class HealthIndicatorController {

    @Autowired
    private HealthIndicatorService healthIndicatorService;

    @Autowired
    private AccessControlService accessControlService;

    @GetMapping("/patient/{patientId}")
    public Response<List<HealthIndicatorDTO>> getHealthIndicatorsByPatientId(@PathVariable Long patientId) {
        if (!accessControlService.canAccessPatient(patientId)) {
            return Response.newFail("无权限访问");
        }
        List<HealthIndicatorDTO> indicators = healthIndicatorService.getHealthIndicatorsByPatientId(patientId);
        return Response.newSuccess(indicators);
    }

    @GetMapping("/patient/{patientId}/range")
    public Response<List<HealthIndicatorDTO>> getIndicatorsByDateRange(
            @PathVariable Long patientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date end
    ) {
        if (!accessControlService.canAccessPatient(patientId)) {
            return Response.newFail("无权限访问");
        }
        List<HealthIndicatorDTO> indicators = healthIndicatorService
                .getHealthIndicatorsByPatientIdAndDateRange(patientId, start, end);
        return Response.newSuccess(indicators);
    }

    @PostMapping("/patient/{patientId}")
    public Response<HealthIndicatorDTO> addHealthIndicator(@PathVariable Long patientId, @RequestBody HealthIndicatorDTO indicatorDTO) {
        if (!accessControlService.canAccessPatient(patientId)) {
            return Response.newFail("无权限访问");
        }
        HealthIndicatorDTO addedIndicator = healthIndicatorService.addHealthIndicator(patientId, indicatorDTO);
        if (addedIndicator != null) {
            return Response.newSuccess(addedIndicator);
        }
        return Response.newFail("添加失败");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE','PATIENT')")
    public Response<HealthIndicatorDTO> updateHealthIndicator(
            @PathVariable Long id,
            @RequestBody HealthIndicatorDTO indicatorDTO
    ) {
        if (!accessControlService.canAccessIndicator(id)) {
            return Response.newFail("无权限访问");
        }
        HealthIndicatorDTO updated = healthIndicatorService.updateHealthIndicator(id, indicatorDTO);
        if (updated != null) {
            return Response.newSuccess(updated);
        }
        return Response.newFail("更新失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<Boolean> deleteHealthIndicator(@PathVariable Long id) {
        if (!accessControlService.canAccessIndicator(id)) {
            return Response.newFail("无权限访问");
        }
        boolean deleted = healthIndicatorService.deleteHealthIndicator(id);
        if (deleted) {
            return Response.newSuccess(true);
        }
        return Response.newFail("删除失败");
    }
}

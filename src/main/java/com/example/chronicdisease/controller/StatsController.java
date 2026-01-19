package com.example.chronicdisease.controller;

import com.example.chronicdisease.Response;
import com.example.chronicdisease.dto.AlertStatsDTO;
import com.example.chronicdisease.dto.IndicatorStatsDTO;
import com.example.chronicdisease.security.SecurityUtil;
import com.example.chronicdisease.security.UserPrincipal;
import com.example.chronicdisease.service.AccessControlService;
import com.example.chronicdisease.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    @Autowired
    private StatsService statsService;

    @Autowired
    private AccessControlService accessControlService;

    @GetMapping("/alerts")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<AlertStatsDTO> alertStats(@RequestParam(required = false) Long patientId) {
        if (patientId == null) {
            UserPrincipal principal = SecurityUtil.getCurrentUser();
            if (principal == null || !"ADMIN".equals(principal.getRole())) {
                return Response.newFail("请指定患者");
            }
        }
        return Response.newSuccess(statsService.getAlertStats(patientId));
    }

    @GetMapping("/indicators/patient/{patientId}")
    public Response<IndicatorStatsDTO> indicatorStats(
            @PathVariable Long patientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date end
    ) {
        if (!accessControlService.canAccessPatient(patientId)) {
            return Response.newFail("无权限访问");
        }
        return Response.newSuccess(statsService.getIndicatorStats(patientId, start, end));
    }
}

package com.example.chronicdisease.controller;

import com.example.chronicdisease.Response;
import com.example.chronicdisease.dto.AlertDTO;
import com.example.chronicdisease.service.AccessControlService;
import com.example.chronicdisease.service.AlertEvaluationService;
import com.example.chronicdisease.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    @Autowired
    private AlertService alertService;

    @Autowired
    private AccessControlService accessControlService;

    @Autowired
    private AlertEvaluationService alertEvaluationService;

    @GetMapping("/patient/{patientId}")
    public Response<List<AlertDTO>> getAlertsByPatientId(@PathVariable Long patientId) {
        if (!accessControlService.canAccessPatient(patientId)) {
            return Response.newFail("无权限访问");
        }
        List<AlertDTO> alerts = alertService.getAlertsByPatientId(patientId);
        return Response.newSuccess(alerts);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<List<AlertDTO>> getAllAlerts() {
        return Response.newSuccess(alertService.getAllAlerts());
    }

    @GetMapping("/unread/patient/{patientId}")
    public Response<List<AlertDTO>> getUnreadAlertsByPatientId(@PathVariable Long patientId) {
        if (!accessControlService.canAccessPatient(patientId)) {
            return Response.newFail("无权限访问");
        }
        List<AlertDTO> unreadAlerts = alertService.getUnreadAlertsByPatientId(patientId);
        return Response.newSuccess(unreadAlerts);
    }

    @PostMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<AlertDTO> createAlert(@PathVariable Long patientId, @RequestBody AlertDTO alertDTO) {
        if (!accessControlService.canAccessPatient(patientId)) {
            return Response.newFail("无权限访问");
        }
        alertDTO.setPatientId(patientId);
        AlertDTO createdAlert = alertService.createAlert(alertDTO);
        if (createdAlert != null) {
            return Response.newSuccess(createdAlert);
        }
        return Response.newFail("创建预警失败");
    }

    @PutMapping("/{id}/handle")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<AlertDTO> handleAlert(@PathVariable Long id, @RequestParam String handler) {
        if (!accessControlService.canAccessAlert(id)) {
            return Response.newFail("无权限访问");
        }
        AlertDTO handledAlert = alertService.handleAlert(id, handler);
        if (handledAlert != null) {
            return Response.newSuccess(handledAlert);
        }
        return Response.newFail("处理预警失败");
    }

    @PutMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<AlertDTO> closeAlert(
            @PathVariable Long id,
            @RequestParam String handler,
            @RequestParam String result,
            @RequestParam(required = false, defaultValue = "false") boolean createFollowup,
            @RequestParam(required = false) String followupContent,
            @RequestParam(required = false) Long doctorId
    ) {
        if (!accessControlService.canAccessAlert(id)) {
            return Response.newFail("无权限访问");
        }
        AlertDTO closed = alertService.closeAlert(id, handler, result, createFollowup, followupContent, doctorId);
        if (closed != null) {
            return Response.newSuccess(closed);
        }
        return Response.newFail("关闭预警失败");
    }

    @PostMapping("/evaluate/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<Boolean> evaluatePatient(@PathVariable Long patientId) {
        boolean evaluated = alertEvaluationService.evaluateLatest(patientId);
        if (!evaluated) {
            return Response.newFail("无指标记录可评估");
        }
        return Response.newSuccess(true);
    }
}


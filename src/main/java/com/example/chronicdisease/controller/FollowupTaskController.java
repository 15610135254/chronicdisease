package com.example.chronicdisease.controller;

import com.example.chronicdisease.Response;
import com.example.chronicdisease.dto.FollowupTaskDTO;
import com.example.chronicdisease.security.SecurityUtil;
import com.example.chronicdisease.security.UserPrincipal;
import com.example.chronicdisease.service.AccessControlService;
import com.example.chronicdisease.service.FollowupTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/followups")
public class FollowupTaskController {
    @Autowired
    private FollowupTaskService followupTaskService;

    @Autowired
    private AccessControlService accessControlService;

    @GetMapping("/patient/{patientId}")
    public Response<List<FollowupTaskDTO>> getByPatient(@PathVariable Long patientId) {
        if (!accessControlService.canAccessPatient(patientId)) {
            return Response.newFail("无权限访问");
        }
        return Response.newSuccess(followupTaskService.getByPatientId(patientId));
    }

    @GetMapping("/me")
    public Response<List<FollowupTaskDTO>> getMyTasks() {
        UserPrincipal principal = SecurityUtil.getCurrentUser();
        if (principal == null) {
            return Response.newFail("未登录");
        }
        if ("PATIENT".equals(principal.getRole())) {
            return Response.newSuccess(followupTaskService.getByUserId(principal.getId()));
        }
        return Response.newSuccess(followupTaskService.getByDoctorId(principal.getId()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<FollowupTaskDTO> create(@RequestBody FollowupTaskDTO dto) {
        return Response.newSuccess(followupTaskService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<FollowupTaskDTO> update(@PathVariable Long id, @RequestBody FollowupTaskDTO dto) {
        if (!accessControlService.canAccessFollowup(id)) {
            return Response.newFail("无权限访问");
        }
        FollowupTaskDTO updated = followupTaskService.update(id, dto);
        if (updated == null) {
            return Response.newFail("随访不存在");
        }
        return Response.newSuccess(updated);
    }

    @PutMapping("/{id}/complete")
    public Response<FollowupTaskDTO> complete(@PathVariable Long id, @RequestParam String feedback) {
        if (!accessControlService.canAccessFollowup(id)) {
            return Response.newFail("无权限访问");
        }
        FollowupTaskDTO completed = followupTaskService.complete(id, feedback);
        if (completed == null) {
            return Response.newFail("随访不存在");
        }
        return Response.newSuccess(completed);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<Boolean> delete(@PathVariable Long id) {
        if (!accessControlService.canAccessFollowup(id)) {
            return Response.newFail("无权限访问");
        }
        boolean deleted = followupTaskService.delete(id);
        if (!deleted) {
            return Response.newFail("删除失败");
        }
        return Response.newSuccess(true);
    }
}

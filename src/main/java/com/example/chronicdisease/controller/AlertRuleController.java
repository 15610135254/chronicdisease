package com.example.chronicdisease.controller;

import com.example.chronicdisease.Response;
import com.example.chronicdisease.dto.AlertRuleDTO;
import com.example.chronicdisease.service.AlertRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alert-rules")
public class AlertRuleController {
    @Autowired
    private AlertRuleService alertRuleService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<List<AlertRuleDTO>> listRules() {
        return Response.newSuccess(alertRuleService.listAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    public Response<AlertRuleDTO> getRule(@PathVariable Long id) {
        AlertRuleDTO dto = alertRuleService.getById(id);
        if (dto == null) {
            return Response.newFail("规则不存在");
        }
        return Response.newSuccess(dto);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Response<AlertRuleDTO> createRule(@RequestBody AlertRuleDTO dto) {
        return Response.newSuccess(alertRuleService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Response<AlertRuleDTO> updateRule(@PathVariable Long id, @RequestBody AlertRuleDTO dto) {
        AlertRuleDTO updated = alertRuleService.update(id, dto);
        if (updated == null) {
            return Response.newFail("规则不存在");
        }
        return Response.newSuccess(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Response<Boolean> deleteRule(@PathVariable Long id) {
        boolean deleted = alertRuleService.delete(id);
        if (!deleted) {
            return Response.newFail("删除失败");
        }
        return Response.newSuccess(true);
    }
}

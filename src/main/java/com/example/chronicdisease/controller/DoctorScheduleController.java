package com.example.chronicdisease.controller;

import com.example.chronicdisease.Response;
import com.example.chronicdisease.dto.DoctorScheduleDTO;
import com.example.chronicdisease.security.SecurityUtil;
import com.example.chronicdisease.security.UserPrincipal;
import com.example.chronicdisease.service.DoctorScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
public class DoctorScheduleController {
    @Autowired
    private DoctorScheduleService doctorScheduleService;

    @GetMapping("/doctor/{doctorId}")
    public Response<List<DoctorScheduleDTO>> getByDoctor(@PathVariable Long doctorId) {
        return Response.newSuccess(doctorScheduleService.getByDoctorId(doctorId));
    }

    @GetMapping("/me")
    public Response<List<DoctorScheduleDTO>> getMySchedules() {
        UserPrincipal principal = SecurityUtil.getCurrentUser();
        if (principal == null) {
            return Response.newFail("未登录");
        }
        return Response.newSuccess(doctorScheduleService.getByDoctorId(principal.getId()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Response<DoctorScheduleDTO> create(@RequestBody DoctorScheduleDTO dto) {
        return Response.newSuccess(doctorScheduleService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Response<DoctorScheduleDTO> update(@PathVariable Long id, @RequestBody DoctorScheduleDTO dto) {
        DoctorScheduleDTO updated = doctorScheduleService.update(id, dto);
        if (updated == null) {
            return Response.newFail("排班不存在");
        }
        return Response.newSuccess(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Response<Boolean> delete(@PathVariable Long id) {
        boolean deleted = doctorScheduleService.delete(id);
        if (!deleted) {
            return Response.newFail("删除失败");
        }
        return Response.newSuccess(true);
    }
}

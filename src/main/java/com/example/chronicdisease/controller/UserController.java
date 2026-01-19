package com.example.chronicdisease.controller;

import com.example.chronicdisease.Response;
import com.example.chronicdisease.dto.UserDTO;
import com.example.chronicdisease.security.SecurityUtil;
import com.example.chronicdisease.security.UserPrincipal;
import com.example.chronicdisease.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Response<List<UserDTO>> listUsers() {
        return Response.newSuccess(userService.listUsers());
    }

    @GetMapping("/doctors")
    public Response<List<UserDTO>> listDoctors() {
        return Response.newSuccess(userService.listUsersByRole("DOCTOR"));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean updated = userService.updateStatus(id, status);
        if (!updated) {
            return Response.newFail("更新失败");
        }
        return Response.newSuccess(true);
    }

    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Boolean> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        boolean updated = userService.resetPassword(id, newPassword);
        if (!updated) {
            return Response.newFail("重置失败");
        }
        return Response.newSuccess(true);
    }

    @GetMapping("/me")
    public Response<UserDTO> getMe() {
        UserPrincipal principal = SecurityUtil.getCurrentUser();
        if (principal == null) {
            return Response.newFail("未登录");
        }
        UserDTO dto = userService.getUserById(principal.getId());
        if (dto == null) {
            return Response.newFail("用户不存在");
        }
        return Response.newSuccess(dto);
    }

    @PutMapping("/me")
    public Response<UserDTO> updateMe(@RequestBody UserDTO userDTO) {
        UserPrincipal principal = SecurityUtil.getCurrentUser();
        if (principal == null) {
            return Response.newFail("未登录");
        }
        UserDTO updated = userService.updateProfile(principal.getId(), userDTO);
        if (updated == null) {
            return Response.newFail("更新失败");
        }
        return Response.newSuccess(updated);
    }

    @PutMapping("/me/password")
    public Response<Boolean> updatePassword(@RequestParam String oldPassword, @RequestParam String newPassword) {
        UserPrincipal principal = SecurityUtil.getCurrentUser();
        if (principal == null) {
            return Response.newFail("未登录");
        }
        boolean updated = userService.updatePassword(principal.getId(), oldPassword, newPassword);
        if (!updated) {
            return Response.newFail("旧密码错误");
        }
        return Response.newSuccess(true);
    }
}

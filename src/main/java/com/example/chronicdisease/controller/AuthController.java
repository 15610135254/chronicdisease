package com.example.chronicdisease.controller;

import com.example.chronicdisease.LoginRequest;
import com.example.chronicdisease.Response;
import com.example.chronicdisease.dto.AuthResponse;
import com.example.chronicdisease.dto.UserDTO;
import com.example.chronicdisease.security.CustomUserDetailsService;
import com.example.chronicdisease.security.JwtTokenProvider;
import com.example.chronicdisease.security.UserPrincipal;
import com.example.chronicdisease.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @PostMapping("/login")
    public Response<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        UserDTO userDTO = userService.login(request.getUsername(), request.getPassword());
        if (userDTO != null) {
            UserPrincipal principal = (UserPrincipal) userDetailsService.loadUserByUsername(userDTO.getUsername());
            String token = tokenProvider.generateToken(principal);
            return Response.newSuccess(new AuthResponse(token, userDTO));
        }
        return Response.newFail("用户名或密码错误");
    }

    @PostMapping("/register")
    public Response<UserDTO> register(@Valid @RequestBody UserDTO userDTO) {
        if (userService.usernameExists(userDTO.getUsername())) {
            return Response.newFail("用户名已存在");
        }
        UserDTO createdUser = userService.createUser(userDTO);
        if (createdUser != null) {
            return Response.newSuccess(createdUser);
        }
        return Response.newFail("注册失败");
    }
}

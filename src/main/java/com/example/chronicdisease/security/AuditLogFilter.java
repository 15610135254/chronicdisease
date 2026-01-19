package com.example.chronicdisease.security;

import com.example.chronicdisease.service.AuditLogService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuditLogFilter extends OncePerRequestFilter {
    @Autowired
    private AuditLogService auditLogService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        filterChain.doFilter(request, response);
        String method = request.getMethod();
        if (!"GET".equalsIgnoreCase(method)) {
            String path = request.getRequestURI();
            String ip = request.getRemoteAddr();
            auditLogService.record("REQUEST", method, path, ip, null);
        }
    }
}

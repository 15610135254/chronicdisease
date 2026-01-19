package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.AuditLog;
import com.example.chronicdisease.dao.AuditLogRepository;
import com.example.chronicdisease.security.SecurityUtil;
import com.example.chronicdisease.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class AuditLogService {
    @Autowired
    private AuditLogRepository auditLogRepository;

    public void record(String action, String method, String path, String ip, String detail) {
        UserPrincipal principal = SecurityUtil.getCurrentUser();
        AuditLog log = new AuditLog();
        if (principal != null) {
            log.setUserId(principal.getId());
            log.setUsername(principal.getUsername());
        }
        log.setAction(action);
        log.setMethod(method);
        log.setPath(path);
        log.setIp(ip);
        log.setDetail(detail);
        log.setCreateTime(new Date());
        auditLogRepository.save(log);
    }
}

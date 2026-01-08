package com.example.PhonaBankTool.Audit.service;

import com.example.PhonaBankTool.Audit.model.AdminAuditLog;
import com.example.PhonaBankTool.Audit.repository.AdminAuditLogRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AdminAuditLogService {

    private final AdminAuditLogRepo adminAuditLogRepo;
    private final Logger log = LoggerFactory.getLogger(AdminAuditLogService.class);

    public AdminAuditLogService(AdminAuditLogRepo adminAuditLogRepo) {
        this.adminAuditLogRepo = adminAuditLogRepo;
    }

    public void logAction(String adminId, String action, String entityName, String entityId, String status) {
        log.info("save admin{{}} action{{}} to audit table", adminId, action);
        AdminAuditLog record = new AdminAuditLog();
        record.setAdminId(adminId);
        record.setAction(action);
        record.setEntityName(entityName);
        record.setEntityId(entityId);
        record.setStatus(status);
        record.setTimestamp(LocalDateTime.now());
        adminAuditLogRepo.save(record);
    }
}

package com.example.PhonaBankTool.Audit.repository;

import com.example.PhonaBankTool.Audit.model.AdminAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminAuditLogRepo extends JpaRepository<AdminAuditLog, Long> {
}

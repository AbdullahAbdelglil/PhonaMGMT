package com.example.PhonaBankTool.Audit.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name= "ADMIN_AUDIT_LOG")
public class AdminAuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ADMIN_AUDIT_LOG_SEQ")
    @SequenceGenerator(name= "ADMIN_AUDIT_LOG_SEQ", sequenceName = "ADMIN_AUDIT_LOG_SEQ", allocationSize = 1)
    private Long id;

    @Column(name="ADMIN_ID")
    private String adminId;

    @Column(name="ACTION")
    private String action;

    @Column(name="ENTITY_NAME")
    private String entityName;

    @Column(name="ENTITY_ID")
    private String entityId;

    @Column(name="TIMESTAMP")
    private LocalDateTime timestamp;

    @Column(name="STATUS")
    private String status;


    public AdminAuditLog() {
    }

    public AdminAuditLog(Long id, String adminId, String action, String entityName, String entityId, LocalDateTime timestamp, String status) {
        this.id = id;
        this.adminId = adminId;
        this.action = action;
        this.entityName = entityName;
        this.entityId = entityId;
        this.timestamp = timestamp;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}

package com.example.PhonaBankTool.DigitalOperation.Maker.dto;

import java.time.LocalDateTime;

public class DigitalOperationMakerRequestSearchCriteria {
    private String entityType;
    private String entityId;
    private String action;
    private String status;
    private String makerId;
    private String checkerId;
    private LocalDateTime createdAtFrom;
    private LocalDateTime createdAtTo;

    public DigitalOperationMakerRequestSearchCriteria(String entityType, String entityId, String action, String status, String makerId, String checkerId, LocalDateTime createdAtFrom, LocalDateTime createdAtTo) {
        this.entityType = entityType;
        this.entityId = entityId;
        this.action = action;
        this.status = status;
        this.makerId = makerId;
        this.checkerId = checkerId;
        this.createdAtFrom = createdAtFrom;
        this.createdAtTo = createdAtTo;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMakerId() {
        return makerId;
    }

    public void setMakerId(String makerId) {
        this.makerId = makerId;
    }

    public String getCheckerId() {
        return checkerId;
    }

    public void setCheckerId(String checkerId) {
        this.checkerId = checkerId;
    }

    public LocalDateTime getCreatedAtFrom() {
        return createdAtFrom;
    }

    public void setCreatedAtFrom(LocalDateTime createdAtFrom) {
        this.createdAtFrom = createdAtFrom;
    }

    public LocalDateTime getCreatedAtTo() {
        return createdAtTo;
    }

    public void setCreatedAtTo(LocalDateTime createdAtTo) {
        this.createdAtTo = createdAtTo;
    }
}

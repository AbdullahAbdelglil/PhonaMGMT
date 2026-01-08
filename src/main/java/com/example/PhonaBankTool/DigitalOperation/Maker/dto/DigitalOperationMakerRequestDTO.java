package com.example.PhonaBankTool.DigitalOperation.Maker.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DigitalOperationMakerRequestDTO {

    private Long id;

    private String entityType;

    private Long entityId;

    private String action;

    private String requestData;

    private String status;

    private Long maker;

    private Long checker;

    private String checkerComment;

    private LocalDateTime createdAt;

    private LocalDateTime checkedAt;

    public DigitalOperationMakerRequestDTO() {
    }

    public DigitalOperationMakerRequestDTO(Long id, String entityType, Long entityId, String action, String requestData, String status, Long maker, Long checker, String checkerComment, LocalDateTime createdAt, LocalDateTime checkedAt) {
        this.id = id;
        this.entityType = entityType;
        this.entityId = entityId;
        this.action = action;
        this.requestData = requestData;
        this.status = status;
        this.maker = maker;
        this.checker = checker;
        this.checkerComment = checkerComment;
        this.createdAt = createdAt;
        this.checkedAt = checkedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getRequestData() {
        return requestData;
    }

    public void setRequestData(String requestData) {
        this.requestData = requestData;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getMaker() {
        return maker;
    }

    public void setMaker(Long maker) {
        this.maker = maker;
    }

    public Long getChecker() {
        return checker;
    }

    public void setChecker(Long checker) {
        this.checker = checker;
    }

    public String getCheckerComment() {
        return checkerComment;
    }

    public void setCheckerComment(String checkerComment) {
        this.checkerComment = checkerComment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(LocalDateTime checkedAt) {
        this.checkedAt = checkedAt;
    }
}

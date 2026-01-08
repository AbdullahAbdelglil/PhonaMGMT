package com.example.PhonaBankTool.UserAccess.UserManagement.dto;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.AddUserRequest;

import java.time.LocalDateTime;

public class UserDTO {
    private Long id;
    private String userId;
    private String name;
    private String deptCode;
    private TitleDTO title;
    private Boolean  active;
    private Boolean superAdmin;
    private Boolean deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UserDTO() {
    }

    public UserDTO(String name, String userId, TitleDTO title) {
        this.name = name;
        this.userId = userId;
        this.title = title;
        this.active = Boolean.TRUE;
        this.superAdmin = Boolean.FALSE;
    }

    public UserDTO(Long id, String userId, String name, String deptCode, TitleDTO title, Boolean active, Boolean superAdmin, Boolean deleted, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.deptCode = deptCode;
        this.title = title;
        this.active = active;
        this.superAdmin = superAdmin;
        this.deleted = deleted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UserDTO(AddUserRequest request) {
        this.name = request.getName();
        this.userId = request.getUserId();
        this.title = request.getTitle();
        this.active = Boolean.TRUE;
        this.superAdmin = Boolean.FALSE;
        this.deleted =  Boolean.FALSE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public TitleDTO getTitle() {
        return title;
    }

    public void setTitle(TitleDTO title) {
        this.title = title;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean isActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Boolean isSuperAdmin() {
        return superAdmin;
    }

    public void setSuperAdmin(Boolean superAdmin) {
        this.superAdmin = superAdmin;
    }

    public Boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public String getDeptCode() {
        return deptCode;
    }

    public void setDeptCode(String deptCode) {
        this.deptCode = deptCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "UserDTO{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", name='" + name + '\'' +
                ", title=" + title +
                ", active=" + active +
                ", superAdmin=" + superAdmin +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}

package com.example.PhonaBankTool.UserAccess.UserManagement.model;

import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Title;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "PH_USERS")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="NAME")
    private String name;

    @Column(name="USER_ID")
    private String userId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name="TITLE_ID")
    private Title title;

    @Column(name = "ACTIVE")
    private Boolean active;

    @Column(name = "SUPER_ADMIN")
    private Boolean superAdmin;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @Column(name = "DELETED")
    private Boolean deleted;

    @Column(name = "DEPARTMENT")
    private String department;

    public User() {
    }
    public User(Long id) {
        this.id = id;
    }

    public User(Long id, String name, String userId, Boolean active, Boolean superAdmin) {
        this.id = id;
        this.name = name;
        this.userId = userId;
        this.active = active;
        this.superAdmin = superAdmin;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Title getTitle() {
        return title;
    }

    public void setTitle(Title title) {
        this.title = title;
    }

    public Boolean getSuperAdmin() {
        return superAdmin;
    }

    public void setSuperAdmin(Boolean superAdmin) {
        this.superAdmin = superAdmin;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    public void onPersist() {
        this.createdAt = LocalDateTime.now();
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }


    public Boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

}

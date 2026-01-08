package com.example.PhonaBankTool.UserAccess.RoleManagement.model;

import com.example.PhonaBankTool.UserAccess.UserManagement.model.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "PH_TITLES")
public class Title {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name= "CODE")
    private String code;

    @Column(name= "NAME")
    private String name;

    @Column(name= "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name= "UPDATED_AT")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "title", fetch = FetchType.LAZY)
    private List<User> users = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "ROLE_ID")
    private Role role;

//    @ManyToMany(fetch = FetchType.LAZY)
//    @JoinTable(
//         name = "PH_TITLE_ROLE",
//         joinColumns = @JoinColumn(name = "TITLE_ID"),
//         inverseJoinColumns = @JoinColumn(name = "ROLE_ID")
//    )
//    private Set<Role> roles;

    public Title() {
    }

    public Title(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @PrePersist
    private void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    private void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

//    public Set<Role> getRoles() {
//        return roles;
//    }
//
//    public void setRoles(Set<Role> roles) {
//        this.roles = roles;
//    }


    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}

package com.example.PhonaBankTool.UserAccess.RoleManagement.model;

import jakarta.persistence.*;
import java.util.Set;

@Entity
@Table(name = "PH_ACTIONS")
public class Action {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "CODE")
    private String code;

    @Column(name = "NAME")
    private String name;

    @ManyToMany(mappedBy = "actions",  fetch = FetchType.LAZY)
    private Set<Role> roles;

    public Action() {
    }

    public Action(Long id, String code, String name) {
        this.id = id;
        this.code = code;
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

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }
}

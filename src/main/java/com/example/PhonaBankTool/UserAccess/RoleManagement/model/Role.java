package com.example.PhonaBankTool.UserAccess.RoleManagement.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "PH_ROLE")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name= "NAME")
    private String name;

    @Column(name= "CODE")
    private String code;

    @Column(name= "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name= "UPDATED_AT")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "role")
    private List<Title> titles = new ArrayList<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name="PH_ROLE_ACTIONS",
            joinColumns = @JoinColumn (name="ROLE_ID"),
            inverseJoinColumns = @JoinColumn(name="ACTION_ID")
    )
    private Set<Action> actions;

    public Role() {
    }

    public Role(String name, String code) {
        this.name = name;
        this.code = code;
    }

    public Role(String name, String code, Set<Action> actions) {
        this.name = name;
        this.code = code;
        this.actions = actions;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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

    public List<Title> getTitles() {
        return titles;
    }

    public void setTitles(List<Title> titles) {
        this.titles = titles;
    }

    public Set<Action> getActions() {
        return actions;
    }

    public void setActions(Set<Action> actions) {
        this.actions = actions;
    }
}

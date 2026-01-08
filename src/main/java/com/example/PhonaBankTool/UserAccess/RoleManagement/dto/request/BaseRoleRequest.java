package com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;
import java.util.Set;

public class BaseRoleRequest implements Serializable {

    @NotBlank(message = "Role name is required")
    private String roleName;

    private String roleCode;

    private Set<Long> actions;

    private Set<Long> titles;

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String name) {
        this.roleName = name;
    }

    public Set<Long> getActions() {
        return actions;
    }

    public void setActions(Set<Long> actions) {
        this.actions = actions;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public Set<Long> getTitles() {
        return titles;
    }

    public void setTitles(Set<Long> titles) {
        this.titles = titles;
    }
}

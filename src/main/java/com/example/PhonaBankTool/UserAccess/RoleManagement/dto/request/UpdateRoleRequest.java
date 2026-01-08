package com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request;


import java.util.Set;

public class UpdateRoleRequest {
    private Set<Long> actions;
    private Set<Long> titles;
    private String roleName;
    private String code;

    public Set<Long> getTitles() {
        return titles;
    }

    public void setTitles(Set<Long> titles) {
        this.titles = titles;
    }


    public Set<Long> getActions() {
        return actions;
    }

    public void setActions(Set<Long> actions) {
        this.actions = actions;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}

package com.example.PhonaBankTool.LoginAndAuthentication.dto;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.ActionDTO;

import java.util.Set;

public class LdapUserDTO {
    private String title;
    private String username;
    private String displayName;
    private String sAMAccountName;
    private String department;
    private Set<ActionDTO> actions;
    private String role;

    public LdapUserDTO() {
    }

    public LdapUserDTO(String title, String username, String displayName, String sAMAccountName, String department) {
        this.title = title;
        this.username = username;
        this.displayName = displayName;
        this.sAMAccountName = sAMAccountName;
        this.department = department;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getsAMAccountName() {
        return sAMAccountName;
    }

    public void setsAMAccountName(String sAMAccountName) {
        this.sAMAccountName = sAMAccountName;
    }


    @Override
    public String toString() {
        return "LdapUserDTO{" +
                "title='" + title + '\'' +
                ", username='" + username + '\'' +
                ", displayName='" + displayName + '\'' +
                ", sAMAccountName='" + sAMAccountName + '\'' +
                '}';
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Set<ActionDTO> getActions() {
        return actions;
    }

    public void setActions(Set<ActionDTO> actions) {
        this.actions = actions;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}

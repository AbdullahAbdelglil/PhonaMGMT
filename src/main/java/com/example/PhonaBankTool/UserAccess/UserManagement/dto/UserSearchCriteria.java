package com.example.PhonaBankTool.UserAccess.UserManagement.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserSearchCriteria {

    @NotBlank
    @Size(min = 6, max = 6, message = "UserId must be 6 digit")
    private String userId;
    private String name;
    private Long roleId;
    private String deptCode;
    private Boolean active;

    public UserSearchCriteria(String userId, String name, Long roleId, String deptCode, Boolean active) {
        this.userId = userId;
        this.name = name;
        this.roleId = roleId;
        this.deptCode = deptCode;
        this.active = active;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getDeptCode() {
        return deptCode;
    }

    public void setDeptCode(String deptCode) {
        this.deptCode = deptCode;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "UserSearchCriteria{" +
                "userId='" + userId + '\'' +
                ", name='" + name + '\'' +
                ", titleId=" + roleId +
                ", deptCode='" + deptCode + '\'' +
                ", active=" + active +
                '}';
    }
}

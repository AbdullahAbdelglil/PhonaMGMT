package com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleDTO;

public class AssignRoleToTitleRequest {

    private RoleDTO role;

    public RoleDTO getRole() {
        return role;
    }

    public void setRole(RoleDTO role) {
        this.role = role;
    }

}

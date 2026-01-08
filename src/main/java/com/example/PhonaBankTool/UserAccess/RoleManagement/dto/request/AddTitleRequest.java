package com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleDTO;
import jakarta.validation.constraints.NotBlank;

public class AddTitleRequest {
    @NotBlank
    private String titleName;
    private String titleCode;
    private RoleDTO role;

    public String getTitleName() {
        return titleName;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName;
    }

    public RoleDTO getRole() {
        return role;
    }

    public void setRole(RoleDTO role) {
        this.role = role;
    }

    public String getTitleCode() {
        return titleCode;
    }

    public void setTitleCode(String titleCode) {
        this.titleCode = titleCode;
    }
}

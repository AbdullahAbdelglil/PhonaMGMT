package com.example.PhonaBankTool.UserAccess.UserManagement.dto.request;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;

import java.io.Serializable;

public class BaseUserRequest implements Serializable {

    private String name;

    private String deptCode;

    private TitleDTO title;

    public BaseUserRequest() {
    }

    public BaseUserRequest(String name, String deptCode) {
        this.name = name;
        this.deptCode = deptCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDeptCode() {
        return deptCode;
    }

    public void setDeptCode(String deptCode) {
        this.deptCode = deptCode;
    }

    public TitleDTO getTitle() {
        return title;
    }

    public void setTitle(TitleDTO title) {
        this.title = title;
    }
}

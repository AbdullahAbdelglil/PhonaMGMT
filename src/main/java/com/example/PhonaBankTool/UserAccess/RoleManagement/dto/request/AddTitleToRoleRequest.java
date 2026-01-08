package com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request;


import java.util.List;

public class AddTitleToRoleRequest {
    private List<Long> titles;

    public List<Long> getTitles() {
        return titles;
    }

    public void setTitles(List<Long> titles) {
        this.titles = titles;
    }
}

package com.example.PhonaBankTool.UserAccess.UserManagement.dto.request;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;

public class AssignTitleToUserRequest {
    private TitleDTO title;

    public TitleDTO getTitle() {
        return title;
    }

    public void setTitle(TitleDTO title) {
        this.title = title;
    }
}

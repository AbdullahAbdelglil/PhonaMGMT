package com.example.PhonaBankTool.UserAccess.UserManagement.dto.request;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import jakarta.validation.constraints.NotNull;

public class UpdateUserRequest extends BaseUserRequest {

    @NotNull(message = "Title is mandatory, can't be null")
    private TitleDTO title;


    public TitleDTO getTitle() {
        return title;
    }

    public void setTitle(TitleDTO title) {
        this.title = title;
    }

}

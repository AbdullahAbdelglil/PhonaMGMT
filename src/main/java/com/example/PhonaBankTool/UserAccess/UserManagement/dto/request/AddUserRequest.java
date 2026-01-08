package com.example.PhonaBankTool.UserAccess.UserManagement.dto.request;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

public class AddUserRequest extends BaseUserRequest implements Serializable {

    @NotBlank(message = "UserId is mandatory, can't be null")
    @Size(min = 6, max = 6, message = "UserId length must be 6 digits")
    private String userId;

    @NotEmpty
    @NotNull(message = "Title is mandatory, can't be null")
    private TitleDTO title;

    public AddUserRequest() {
    }

    public AddUserRequest(String name, String branchCode, String userId, TitleDTO title, boolean active) {
        super(name, branchCode);
        this.userId = userId;
        this.title = title;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public TitleDTO getTitle() {
        return title;
    }

    public void setTitle(TitleDTO title) {
        this.title = title;
    }

}

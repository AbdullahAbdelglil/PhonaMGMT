package com.example.PhonaBankTool.UserAccess.UserManagement.dto;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import org.springframework.stereotype.Component;

@Component
public class UserDisplayDTO {
    private String userId;
    private String username;
    private String deptCode;
    private TitleDTO title;
    private Boolean active;
    private Boolean deleted;

    public UserDisplayDTO() {
    }

    public UserDisplayDTO(String userId, String username, String deptCode, TitleDTO title, Boolean active, Boolean deleted) {
        this.userId = userId;
        this.username = username;
        this.deptCode = deptCode;
        this.title = title;
        this.active = active;
        this.deleted = deleted;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
}

package com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.ActionDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Title;

import java.util.List;
import java.util.Set;

public class AddRoleRequest extends RoleDTO {
    private List<Title> titles;

    public AddRoleRequest(Long id, String roleName, String code, Set<ActionDTO> actions, List<Title> titles) {
        super(id, roleName, code, actions);
        this.titles = titles;
    }

    public List<Title> getTitles() {
        return titles;
    }

    public void setTitles(List<Title> titles) {
        this.titles = titles;
    }
}

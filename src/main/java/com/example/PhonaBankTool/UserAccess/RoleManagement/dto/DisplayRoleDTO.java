package com.example.PhonaBankTool.UserAccess.RoleManagement.dto;

import java.util.List;
import java.util.Set;

public class DisplayRoleDTO extends RoleDTO{

    public DisplayRoleDTO(Long id, String roleName, String code, Set<ActionDTO> actions, List<RoleTitleDTO> titles) {
        super(id, roleName, code, actions);
        this.titles = titles;
    }

    private List<RoleTitleDTO> titles;

    public List<RoleTitleDTO> getTitles() {
        return titles;
    }

    public void setTitles(List<RoleTitleDTO> titles) {
        this.titles = titles;
    }
}

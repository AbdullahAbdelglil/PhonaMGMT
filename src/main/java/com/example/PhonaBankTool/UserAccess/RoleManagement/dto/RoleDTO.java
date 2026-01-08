package com.example.PhonaBankTool.UserAccess.RoleManagement.dto;


import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.BaseRoleRequest;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class RoleDTO {
    private Long id;
    private String roleName;
    private String code;
    private Set<ActionDTO> actions;

    public RoleDTO() {
    }

    public RoleDTO(Long id, String roleName, String code, Set<ActionDTO> actions) {
        this.id = id;
        this.roleName = roleName;
        this.code = code;
        this.actions = actions;
    }

    public RoleDTO(String roleName) {
        this.roleName = roleName;
    }

    public RoleDTO(BaseRoleRequest request) {
        this.roleName = request.getRoleName();
        this.actions = request.getActions().stream().map(ActionDTO::new).collect(Collectors.toSet());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Override
    public String toString() {
        return "RoleDTO{" +
                "id=" + id +
                ", roleName='" + roleName + '\'' +
                '}';
    }

    public Set<ActionDTO> getActions() {
        return actions;
    }

    public void setActions(Set<ActionDTO> actions) {
        this.actions = actions;
    }

}

package com.example.PhonaBankTool.UserAccess.RoleManagement.dto;


import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.AddTitleRequest;

public class TitleDTO {
    private Long id;
    private String titleName;
    private String code;
    private RoleDTO role;

    public TitleDTO() {
    }


    public TitleDTO(Long id, String titleName, String code, RoleDTO role) {
        this.id = id;
        this.titleName = titleName;
        this.code = code;
        this.role = role;
    }

    public TitleDTO(String titleName, String code) {
        this.titleName = titleName;
        this.code = code;
    }

    public TitleDTO(AddTitleRequest request) {
        this.titleName = request.getTitleName();
        this.code = request.getTitleCode();
        this.role = request.getRole();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitleName() {
        return titleName;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public RoleDTO getRole() {
        return role;
    }

    public void setRole(RoleDTO role) {
        this.role = role;
    }

//    public Set<RoleDTO> getRoles() {
//        return roles;
//    }
//
//    public void setRoles(Set<RoleDTO> roles) {
//        this.roles = roles;
//    }

    @Override
    public String toString() {
        return "TitleDTO{" +
                "id=" + id +
                ", titleName='" + titleName + '\'' +
                ", code='" + code + '\'' +
                ", role=" + role +
                '}';
    }


}

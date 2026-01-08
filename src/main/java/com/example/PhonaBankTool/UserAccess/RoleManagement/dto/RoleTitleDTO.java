package com.example.PhonaBankTool.UserAccess.RoleManagement.dto;


public class RoleTitleDTO {
    private Long titleId;
    private String titleName;
    private String titleCode;

    public RoleTitleDTO(TitleDTO titleDTO) {
        this.titleId = titleDTO.getId();
        this.titleName = titleDTO.getTitleName();
        this.titleCode = titleDTO.getCode();
    }

    public Long getTitleId() {
        return titleId;
    }

    public void setTitleId(Long titleId) {
        this.titleId = titleId;
    }

    public String getTitleName() {
        return titleName;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName;
    }

    public String getTitleCode() {
        return titleCode;
    }

    public void setTitleCode(String titleCode) {
        this.titleCode = titleCode;
    }
}

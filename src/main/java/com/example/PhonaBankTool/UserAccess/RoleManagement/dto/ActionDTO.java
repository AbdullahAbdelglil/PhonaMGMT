package com.example.PhonaBankTool.UserAccess.RoleManagement.dto;


import java.io.Serializable;

public class ActionDTO implements Serializable {
    private Long id;
    private String code;
    private String name;

    public ActionDTO() {
    }

    public ActionDTO(Long id) {
        this.id = id;
    }

    public ActionDTO(Long id, String code, String name) {
        this.id = id;
        this.code = code;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "UseCaseDTO{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}

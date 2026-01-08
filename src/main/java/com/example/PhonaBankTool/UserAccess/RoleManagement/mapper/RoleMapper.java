package com.example.PhonaBankTool.UserAccess.RoleManagement.mapper;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Role;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = ActionMapper.class)
public interface RoleMapper {

    @Mapping(source = "name", target = "roleName")
    RoleDTO toDto(Role role);

    @Mapping(source = "roleName", target = "name")
    Role toEntity(RoleDTO dto);
}

package com.example.PhonaBankTool.UserAccess.RoleManagement.mapper;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.ActionDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Action;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ActionMapper {

    ActionDTO toDto(Action action);

    Action toEntity(ActionDTO dto);
}

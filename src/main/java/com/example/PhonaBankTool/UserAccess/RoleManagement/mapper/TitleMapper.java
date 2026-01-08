package com.example.PhonaBankTool.UserAccess.RoleManagement.mapper;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Title;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = RoleMapper.class)
public interface TitleMapper {


    @Mapping(source = "name", target = "titleName")
    TitleDTO toDto(Title title);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(source = "titleName", target = "name")
    Title toEntity(TitleDTO dto);
}

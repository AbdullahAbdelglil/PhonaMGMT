package com.example.PhonaBankTool.UserAccess.UserManagement.mapper;

import com.example.PhonaBankTool.UserAccess.RoleManagement.mapper.TitleMapper;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.model.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = TitleMapper.class)
public interface UserMapper {

    UserDTO toDto(User user);

    User toEntity(UserDTO dto);
}

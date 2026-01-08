package com.example.PhonaBankTool.UserAccess.UserManagement.service;

import com.example.PhonaBankTool.LoginAndAuthentication.dto.LdapUserDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDisplayDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserSearchCriteria;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.BaseUserRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;


public interface UserService {
    Page<UserDTO> findAll(Pageable page);
    UserDTO findById(Long id);
    Page<UserDTO> search(UserSearchCriteria criteria, Pageable pageable);
    LdapUserDTO searchAD(String userId);
    Optional<UserDTO> findByUserId(String userId);
    UserDTO save(UserDTO user);
    void deactivate(String id);
    void activate(String id);
    void delete(String id);
    boolean existsByUserId(String userId);
    UserDTO update(String userId, BaseUserRequest request);
    void promoteToSuperAdmin(String userId);
    UserDTO assignTitleToUser(String userId, TitleDTO title);
    UserDisplayDTO mapToUserDisplayDTO(UserDTO userDTO);
}

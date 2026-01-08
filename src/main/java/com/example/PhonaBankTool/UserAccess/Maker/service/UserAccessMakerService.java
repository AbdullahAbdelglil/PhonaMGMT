package com.example.PhonaBankTool.UserAccess.Maker.service;

import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.UserAccess.Maker.dto.MakerAdminRequestSearchCriteria;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.*;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.AddUserRequest;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.AssignTitleToUserRequest;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.BaseUserRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserAccessMakerService {

    // search
    Page<MakerRequestDTO> getCurrentMakerAdminRequests(Pageable pageable);
    Page<MakerRequestDTO> search(String query, Pageable pageable);

    // User-Related Actions
    MakerRequestDTO addUser(AddUserRequest request) throws JsonProcessingException;
    MakerRequestDTO editUser(String userId, BaseUserRequest request) throws JsonProcessingException;
    MakerRequestDTO deleteUser(String userId) throws JsonProcessingException;
    MakerRequestDTO activateUser(String userId) throws JsonProcessingException;
    MakerRequestDTO deactivateUser(String userId) throws JsonProcessingException;
    MakerRequestDTO assignTitleToUser(String userId, AssignTitleToUserRequest assignTitleToUserRequest) throws JsonProcessingException;

    // Title-Related Actions
    MakerRequestDTO addTitle(AddTitleRequest request) throws JsonProcessingException;
    MakerRequestDTO changeTitleRole(Long titleId, AssignRoleToTitleRequest request) throws JsonProcessingException;
    MakerRequestDTO deleteTitle(Long titleId) throws JsonProcessingException;

    // Role-Related Actions
    MakerRequestDTO addRole(AddRoleRequest request) throws JsonProcessingException;
    MakerRequestDTO updateRole(Long roleId, UpdateRoleRequest request) throws JsonProcessingException;
    MakerRequestDTO deleteRole(Long roleId) throws JsonProcessingException;

}

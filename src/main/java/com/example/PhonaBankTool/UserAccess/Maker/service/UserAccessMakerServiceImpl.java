package com.example.PhonaBankTool.UserAccess.Maker.service;

import com.example.PhonaBankTool.Audit.service.AdminAuditLogService;
import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.DigitalOperation.Checker.mapper.MakerRequestDTOMapper;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.*;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.role.RoleService;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.title.TitleService;
import com.example.PhonaBankTool.UserAccess.UserAccessActions;
import com.example.PhonaBankTool.UserAccess.Maker.dto.MakerAdminRequestSearchCriteria;
import com.example.PhonaBankTool.Common.ActionType;
import com.example.PhonaBankTool.Common.EntityType;
import com.example.PhonaBankTool.UserAccess.Maker.model.MakerAdminRequest;
import com.example.PhonaBankTool.Common.RequestStatus;
import com.example.PhonaBankTool.UserAccess.Maker.repository.MakerAdminRequestRepo;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.AddUserRequest;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.AssignTitleToUserRequest;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.BaseUserRequest;
import com.example.PhonaBankTool.UserAccess.UserManagement.service.UserService;
import com.example.PhonaBankTool.Util.SecurityUtil;
import com.example.PhonaBankTool.Util.StringUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserAccessMakerServiceImpl implements UserAccessMakerService {

    private final MakerAdminRequestRepo makerAdminRequestRepo;
    private final SecurityUtil securityUtil;
    private final ObjectMapper objectMapper;
    private final AdminAuditLogService adminAuditLogService;
    private final UserService userService;
    private final TitleService titleService;
    private final RoleService roleService;
    private final MakerRequestDTOMapper makerRequestDTOMapper;

    public UserAccessMakerServiceImpl(MakerAdminRequestRepo makerAdminRequestRepo, SecurityUtil securityUtil, ObjectMapper objectMapper, AdminAuditLogService adminAuditLogService, UserService userService, TitleService titleService, RoleService roleService, MakerRequestDTOMapper makerRequestDTOMapper) {
        this.makerAdminRequestRepo = makerAdminRequestRepo;
        this.securityUtil = securityUtil;
        this.objectMapper = objectMapper;
        this.adminAuditLogService = adminAuditLogService;
        this.userService = userService;
        this.titleService = titleService;
        this.roleService = roleService;
        this.makerRequestDTOMapper = makerRequestDTOMapper;
    }

    @Override
    @Transactional
    public MakerRequestDTO addUser(AddUserRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.ADD_USER.name());

        String userId = request.getUserId();
        if(userId!=null) userId=userId.trim();
        if(userId==null || userId.isEmpty()) {
            throw new IllegalArgumentException("User id is required");
        }
        if(request.getTitle()==null || request.getTitle().getId()==null) {
            throw new IllegalArgumentException("Title is required to create a new user, please select one");
        }

        MakerAdminRequest addUserRequest = generateRequest(
                EntityType.USER.name(),
                null,
                ActionType.ADD.name(),
                request,
                null
        );

        logAdminAction(addUserRequest);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(addUserRequest));
    }

    @Override
    @Transactional
    public MakerRequestDTO editUser(String userId, BaseUserRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.EDIT_USER.name());

        if(!userService.existsByUserId(userId)) {
            throw new IllegalArgumentException("User not found with id: "+userId);
        }
        UserDTO dbUser = userService.findByUserId(userId).orElseThrow();
        MakerAdminRequest editUserRequest = generateRequest(
                EntityType.USER.name(),
                userId,
                ActionType.EDIT.name(),
                request,
                dbUser
        );

        logAdminAction(editUserRequest);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(editUserRequest));
    }

    @Override
    @Transactional
    public MakerRequestDTO deleteUser(String userId) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.DELETE_USER.name());

        if(!userService.existsByUserId(userId)) {
            throw new IllegalArgumentException("User not found with id: "+userId);
        }
        UserDTO dbUser = userService.findByUserId(userId).orElseThrow();
        MakerAdminRequest deleteUserRequest = generateRequest(
                EntityType.USER.name(),
                userId,
                ActionType.DELETE.name(),
                null,
                dbUser
        );

        logAdminAction(deleteUserRequest);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(deleteUserRequest));
    }

    @Override
    @Transactional
    public MakerRequestDTO activateUser(String userId) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.ACTIVATE_USER.name());

        if(!userService.existsByUserId(userId)) {
            throw new IllegalArgumentException("User not found with id: "+userId);
        }
        UserDTO dbUser = userService.findByUserId(userId).orElseThrow();
        MakerAdminRequest activateUserRequest = generateRequest(
                EntityType.USER.name(),
                userId,
                ActionType.ACTIVATE_USER.name(),
                null,
                dbUser
        );

        logAdminAction(activateUserRequest);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(activateUserRequest));
    }

    @Override
    @Transactional
    public MakerRequestDTO deactivateUser(String userId) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.DEACTIVATE_USER.name());

        if(!userService.existsByUserId(userId)) {
            throw new IllegalArgumentException("User not found with id: "+userId);
        }
        UserDTO dbUser = userService.findByUserId(userId).orElseThrow();
        MakerAdminRequest deactivateUserRequest = generateRequest(
                EntityType.USER.name(),
                userId,
                ActionType.DEACTIVATE_USER.name(),
                null,
                dbUser
        );

        logAdminAction(deactivateUserRequest);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(deactivateUserRequest));
    }

    @Override
    public MakerRequestDTO assignTitleToUser(String userId, AssignTitleToUserRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.ASSIGN_TITlE_TO_USER.name());

        if (userId == null) {
            throw new IllegalArgumentException("UserId is required");
        }
        if (request.getTitle() == null || request.getTitle().getId() == null) {
            throw new IllegalArgumentException("Title is required to change the selected user's title, please select one");
        }
        UserDTO dbUser = userService.findByUserId(userId).orElseThrow();
        MakerAdminRequest changeUserTitleRequest = generateRequest(
                EntityType.USER.name(),
                userId,
                ActionType.CHANGE_USER_TITLE.name(),
                request,
                dbUser
        );

        logAdminAction(changeUserTitleRequest);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(changeUserTitleRequest));
    }

    @Override
    @Transactional
    public MakerRequestDTO addTitle(AddTitleRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.ADD_TITLE.name());

        String titleName = request.getTitleName();
        if (titleName != null) titleName = titleName.trim();
        if (titleName == null || titleName.isEmpty()) {
            throw new IllegalArgumentException("Title name is required");
        }
        if (request.getRole() == null || request.getRole().getId() == null) {
            throw new IllegalArgumentException("Role is required to create new title, please select one");
        }

        MakerAdminRequest addTitleRequest = generateRequest(
                EntityType.TITLE.name(),
                null,
                ActionType.ADD.name(),
                request,
                null
        );

        logAdminAction(addTitleRequest);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(addTitleRequest));
    }

    @Override
    @Transactional
    public MakerRequestDTO changeTitleRole(Long titleId, AssignRoleToTitleRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.ASSIGN_ROLE_TO_TITlE.name());

        if (titleId == null) {
            throw new IllegalArgumentException("Title id is required");
        }
        if (request.getRole() == null || request.getRole().getId() == null) {
            throw new IllegalArgumentException("Role is required to update the selected title's role, please select one");
        }
        TitleDTO dbTitle = titleService.findById(titleId);
        MakerAdminRequest assignRolesToTitleRequest = generateRequest(
                EntityType.TITLE.name(),
                StringUtil.getStringValue(titleId),
                ActionType.UPDATE_TITLE_ROLE.name(),
                request,
                dbTitle
        );

        logAdminAction(assignRolesToTitleRequest);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(assignRolesToTitleRequest));
    }

    @Override
    public MakerRequestDTO deleteTitle(Long titleId) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.DELETE_TITLE.name());
        TitleDTO dbTitle = titleService.findById(titleId);

        MakerAdminRequest updateRoleActions = generateRequest(
                EntityType.TITLE.name(),
                StringUtil.getStringValue(titleId),
                ActionType.DELETE.name(),
                null,
                dbTitle
        );

        logAdminAction(updateRoleActions);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(updateRoleActions));
    }

    @Override
    public MakerRequestDTO addRole(AddRoleRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.ADD_ROLE.name());

        if (request.getRoleName()==null) {
            throw new IllegalArgumentException("Role name is required");
        }

        if (request.getActions()==null || request.getActions().isEmpty()) {
            throw new IllegalArgumentException("Please select at least one action for this role");
        }

        MakerAdminRequest addRoleRequest = generateRequest(
                EntityType.ROLE.name(),
                null,
                ActionType.ADD.name(),
                request,
                null
        );

        logAdminAction(addRoleRequest);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(addRoleRequest));
    }

    @Override
    public MakerRequestDTO updateRole(Long roleId, UpdateRoleRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.EDIT_ROLE.name());

        if(request.getActions()==null || request.getActions().isEmpty()) {
            throw new IllegalArgumentException("Please select at least one action to add to the selected role");
        }
        RoleDTO dbRole = roleService.findById(roleId).orElseThrow();
        MakerAdminRequest updateRoleActions = generateRequest(
                EntityType.ROLE.name(),
                StringUtil.getStringValue(roleId),
                ActionType.EDIT.name(),
                request,
                dbRole
        );

        logAdminAction(updateRoleActions);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(updateRoleActions));
    }

    @Override
    public MakerRequestDTO deleteRole(Long roleId) throws JsonProcessingException {
        securityUtil.checkActionAuthority(UserAccessActions.DELETE_ROLE.name());

        RoleDTO dbRole = roleService.findById(roleId).orElseThrow();
        MakerAdminRequest updateRoleActions = generateRequest(
                EntityType.ROLE.name(),
                StringUtil.getStringValue(roleId),
                ActionType.DELETE.name(),
                null,
                dbRole
        );

        logAdminAction(updateRoleActions);
        return mapToMakerRequestDTO(makerAdminRequestRepo.save(updateRoleActions));
    }

    @Override
    public Page<MakerRequestDTO> getCurrentMakerAdminRequests(Pageable pageable) {
        UserDTO currentUser = securityUtil.getCurrentUserDetails();
        return makerAdminRequestRepo.findMakerAdminRequestByMakerId(currentUser.getId(), pageable).map(this::mapToMakerRequestDTO);
    }

    @Override
    public Page<MakerRequestDTO> search(String query, Pageable pageable) {
        securityUtil.checkActionAuthority(UserAccessActions.VALIDATE_USER_ACCESS_MAKER_REQUESTS.name());
        return makerAdminRequestRepo.globalSearch(query, pageable).map(this::mapToMakerRequestDTO);
    }

    private MakerAdminRequest generateRequest(String entityType,
                                              String entityId,
                                              String action,
                                              Object requestData,
                                              Object oldData) throws JsonProcessingException {
        MakerAdminRequest request = new MakerAdminRequest();
        String payload = objectMapper.writeValueAsString(requestData);
        String dbOldData = objectMapper.writeValueAsString(oldData);
        UserDTO currentUser = securityUtil.getCurrentUserDetails();
        request.setEntityType(entityType);
        request.setEntityId(entityId);
        request.setAction(action);
        request.setRequestData(payload);
        request.setOldData(dbOldData);
        request.setMakerId(currentUser.getUserId());
        request.setStatus(RequestStatus.PENDING.name());
        request.setCreatedAt(LocalDateTime.now());

        return request;
    }

    private void logAdminAction(MakerAdminRequest request) {
        UserDTO currentAdmin = securityUtil.getCurrentUserDetails();
        adminAuditLogService.logAction(
                currentAdmin.getId().toString(),
                request.getAction(),
                request.getEntityType(),
                StringUtil.getStringValue(request.getEntityId()),
                request.getStatus()
        );
    }

    private MakerRequestDTO mapToMakerRequestDTO(MakerAdminRequest request) {
        try {
            return makerRequestDTOMapper.mapMakerRequestToCheckerResponse(request);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}

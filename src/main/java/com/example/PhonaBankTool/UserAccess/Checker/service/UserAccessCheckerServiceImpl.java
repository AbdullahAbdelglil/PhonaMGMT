package com.example.PhonaBankTool.UserAccess.Checker.service;

import com.example.PhonaBankTool.Audit.model.ActionStatus;
import com.example.PhonaBankTool.Audit.model.AdminAction;
import com.example.PhonaBankTool.Audit.service.AdminAuditLogService;
import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.DigitalOperation.Checker.mapper.MakerRequestDTOMapper;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.*;
import com.example.PhonaBankTool.UserAccess.UserAccessActions;
import com.example.PhonaBankTool.Common.ActionType;
import com.example.PhonaBankTool.Common.EntityType;
import com.example.PhonaBankTool.UserAccess.Maker.model.MakerAdminRequest;
import com.example.PhonaBankTool.Common.RequestStatus;
import com.example.PhonaBankTool.UserAccess.Maker.repository.MakerAdminRequestRepo;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.role.RoleService;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.title.TitleService;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.AddUserRequest;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.AssignTitleToUserRequest;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.BaseUserRequest;
import com.example.PhonaBankTool.UserAccess.UserManagement.service.UserService;
import com.example.PhonaBankTool.Util.SecurityUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserAccessCheckerServiceImpl implements UserAccessCheckerService {
    private final MakerAdminRequestRepo makerAdminRequestRepo;
    private final UserService userService;
    private final TitleService  titleService;
    private final RoleService roleService;
    private final ObjectMapper objectMapper;
    private final SecurityUtil securityUtil;
    private final AdminAuditLogService adminAuditLogService;
    private final MakerRequestDTOMapper makerRequestDTOMapper;

    public UserAccessCheckerServiceImpl(MakerAdminRequestRepo makerAdminRequestRepo,
                                        UserService userService,
                                        TitleService titleService, RoleService roleService,
                                        ObjectMapper objectMapper,
                                        SecurityUtil securityUtil, AdminAuditLogService adminAuditLogService, MakerRequestDTOMapper makerRequestDTOMapper) {
        this.makerAdminRequestRepo = makerAdminRequestRepo;
        this.userService = userService;
        this.titleService = titleService;
        this.roleService = roleService;
        this.objectMapper = objectMapper;
        this.securityUtil = securityUtil;
        this.adminAuditLogService = adminAuditLogService;
        this.makerRequestDTOMapper = makerRequestDTOMapper;
    }

    @Override
    public Page<MakerRequestDTO> getAllRequests(Pageable pageable) {
        securityUtil.checkActionAuthority(UserAccessActions.VALIDATE_USER_ACCESS_MAKER_REQUESTS.name());
        return makerAdminRequestRepo.findAllByOrderByCreatedAtDesc(pageable).map(this::mapToMakerRequestDTO);
    }

    @Override
    public MakerRequestDTO getRequestById(Long id) {
        securityUtil.checkActionAuthority(UserAccessActions.VALIDATE_USER_ACCESS_MAKER_REQUESTS.name());
        return mapToMakerRequestDTO(makerAdminRequestRepo.findById(id).orElseThrow());
    }

    @Override
    public MakerRequestDTO approveRequest(Long requestId) {
        securityUtil.checkActionAuthority(UserAccessActions.APPROVE_USER_ACCESS_MAKER_REQUESTS.name());

        MakerAdminRequest request = makerAdminRequestRepo.findById(requestId).orElseThrow();
        String actionStatus = "";
        try {
            UserDTO currentUser = securityUtil.getCurrentUserDetails();
            String entity = request.getEntityType();
            if (entity.equals(EntityType.USER.name())) {
                handleUserRelatedActions(request);
            } else if (entity.equals(EntityType.TITLE.name())) {
                handleTitleRelatedActions(request);
            } else if (entity.equals(EntityType.ROLE.name())) {
                handleRoleRelatedActions(request);
            }
            request.setStatus(RequestStatus.APPROVED.name());
            request.setCheckedAt(LocalDateTime.now());
            request.setCheckerId(currentUser.getUserId());
            request = makerAdminRequestRepo.save(request);
            actionStatus = ActionStatus.SUCCESS.name();
        } catch (Exception e) {
            actionStatus = ActionStatus.FAILED.name();
            throw new RuntimeException("Approve Request failed, cause: "+e.getMessage());
        } finally {
            logAdminAction(AdminAction.APPROVE_REQUEST.name(),
                    EntityType.MAKER_ADMIN_REQUEST.name(),
                    request.getId().toString(),
                    actionStatus);
        }
        return mapToMakerRequestDTO(request);
    }

    @Override
    public MakerRequestDTO rejectRequest(Long requestId, String comment) {
        securityUtil.checkActionAuthority(UserAccessActions.REJECT_USER_ACCESS_MAKER_REQUESTS.name());

        MakerAdminRequest request = makerAdminRequestRepo.findById(requestId).orElseThrow();
        String actionStatus = "";
        try {
            UserDTO currentUser = securityUtil.getCurrentUserDetails();
            request.setStatus(RequestStatus.REJECTED.name());
            request.setCheckerComment(comment);
            request.setCheckerId(currentUser.getUserId());
            request.setCheckedAt(LocalDateTime.now());
            request = makerAdminRequestRepo.save(request);
            actionStatus = ActionStatus.SUCCESS.name();
        } catch (Exception e) {
            actionStatus = ActionStatus.FAILED.name();
            throw new RuntimeException("Reject Request failed, cause:"+e.getMessage());
        } finally {
            logAdminAction(AdminAction.REJECT_REQUEST.name(),
                    EntityType.MAKER_ADMIN_REQUEST.name(),
                    request.getId().toString(),
                    actionStatus);
        }
        return mapToMakerRequestDTO(request);
    }

    private void handleUserRelatedActions(MakerAdminRequest request) throws JsonProcessingException {
        String actionType = request.getAction();
        if (actionType.equals(ActionType.ADD.name())) {
            AddUserRequest addRequest = objectMapper.readValue(request.getRequestData(), AddUserRequest.class);
            userService.save(new UserDTO(addRequest));
        } else if (actionType.equals(ActionType.EDIT.name())) {
            BaseUserRequest updateRequest = objectMapper.readValue(request.getRequestData(), BaseUserRequest.class);
            userService.update(request.getEntityId(), updateRequest);
        } else if (actionType.equals(ActionType.DELETE.name())) {
            String userId = request.getEntityId();
            userService.delete(userId);
        } else if (actionType.equals(ActionType.ACTIVATE_USER.name())) {
            String userId = request.getEntityId();
            userService.activate(userId);
        } else if (actionType.equals(ActionType.DEACTIVATE_USER.name())) {
            String userId = request.getEntityId();
            userService.deactivate(userId);
        } else if (actionType.equals(ActionType.CHANGE_USER_TITLE.name())) {
            AssignTitleToUserRequest assignRequest = objectMapper.readValue(request.getRequestData(), AssignTitleToUserRequest.class);
            userService.assignTitleToUser(request.getEntityId(), assignRequest.getTitle());
        }
    }

    private void handleTitleRelatedActions(MakerAdminRequest request) throws JsonProcessingException {
        String actionType = request.getAction();
        if(actionType.equals(ActionType.ADD.name())) {
            AddTitleRequest addRequest = objectMapper.readValue(request.getRequestData(), AddTitleRequest.class);
            titleService.save(new TitleDTO(addRequest));
        } else if(actionType.equals(ActionType.UPDATE_TITLE_ROLE.name())) {
            AssignRoleToTitleRequest assignRequest = objectMapper.readValue(request.getRequestData(), AssignRoleToTitleRequest.class);
            titleService.changeTitleRole(Long.parseLong(request.getEntityId()), assignRequest);
        } else if(actionType.equals(ActionType.DELETE.name())) {
            titleService.delete(Long.parseLong(request.getEntityId()));
        }
    }

    private void handleRoleRelatedActions(MakerAdminRequest request) throws JsonProcessingException {
        String actionType = request.getAction();
        if(actionType.equals(ActionType.ADD.name())) {
            AddRoleRequest addRequest = objectMapper.readValue(request.getRequestData(), AddRoleRequest.class);
            roleService.save(addRequest);
        } else if(actionType.equals(ActionType.EDIT.name())) {
            UpdateRoleRequest assignRequest = objectMapper.readValue(request.getRequestData(), UpdateRoleRequest.class);
            roleService.updateRole(Long.parseLong(request.getEntityId()), assignRequest);
        } else if(actionType.equals(ActionType.DELETE.name())) {
            roleService.delete(Long.parseLong(request.getEntityId()));
        }
    }

    private void logAdminAction(String action, String entityName, String entityId, String status) {
        UserDTO currentAdmin = securityUtil.getCurrentUserDetails();
        adminAuditLogService.logAction(
                currentAdmin.getUserId(),
                action,
                entityName,
                entityId,
                status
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

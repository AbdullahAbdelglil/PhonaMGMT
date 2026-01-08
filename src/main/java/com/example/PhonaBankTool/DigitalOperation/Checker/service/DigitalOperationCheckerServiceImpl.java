package com.example.PhonaBankTool.DigitalOperation.Checker.service;

import com.example.PhonaBankTool.Audit.model.ActionStatus;
import com.example.PhonaBankTool.Audit.model.AdminAction;
import com.example.PhonaBankTool.Audit.service.AdminAuditLogService;
import com.example.PhonaBankTool.Common.ActionType;
import com.example.PhonaBankTool.Common.EntityType;
import com.example.PhonaBankTool.Common.RequestStatus;
import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.DigitalOperation.Checker.mapper.MakerRequestDTOMapper;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.service.BeneficiaryService;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.service.ClientService;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.service.ClientTransfersService;
import com.example.PhonaBankTool.DigitalOperation.DigitalOperationActions;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.request.AddBeneficiaryRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.request.RemoveBeneficiaryRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.model.DigitalOperationMakerRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.repository.DigitalOperationMakerRequestRepo;
import com.example.PhonaBankTool.UserAccess.UserAccessActions;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.Util.SecurityUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DigitalOperationCheckerServiceImpl implements DigitalOperationCheckerService {
    private final DigitalOperationMakerRequestRepo digitalOperationMakerRequestRepo;
    private final ClientService clientService;
    private final BeneficiaryService beneficiaryService;
    private final ClientTransfersService clientTransfersService;
    private final ObjectMapper objectMapper;
    private final MakerRequestDTOMapper makerRequestDTOMapper;
    private final SecurityUtil securityUtil;
    private final AdminAuditLogService adminAuditLogService;

    public DigitalOperationCheckerServiceImpl(DigitalOperationMakerRequestRepo digitalOperationMakerRequestRepo,
                                              ClientService clientService, BeneficiaryService beneficiaryService, ClientTransfersService clientTransfersService,
                                              ObjectMapper objectMapper, MakerRequestDTOMapper makerRequestDTOMapper,
                                              SecurityUtil securityUtil, AdminAuditLogService adminAuditLogService) {
        this.digitalOperationMakerRequestRepo = digitalOperationMakerRequestRepo;
        this.clientService = clientService;
        this.beneficiaryService = beneficiaryService;
        this.clientTransfersService = clientTransfersService;
        this.objectMapper = objectMapper;
        this.makerRequestDTOMapper = makerRequestDTOMapper;
        this.securityUtil = securityUtil;
        this.adminAuditLogService = adminAuditLogService;
    }

    @Override
    public Page<MakerRequestDTO> getAllRequests(Pageable pageable) {
        securityUtil.checkActionAuthority(DigitalOperationActions.VALIDATE_DIGITAL_OPERATION_MAKER_REQUESTS.name());
        Page<DigitalOperationMakerRequest> result = digitalOperationMakerRequestRepo.findAllByOrderByCreatedAtDesc(pageable);
        return result.map(this::mapToMakerRequestDTO);
    }

    @Override
    public MakerRequestDTO getRequestById(Long id) {
        securityUtil.checkActionAuthority(DigitalOperationActions.VALIDATE_DIGITAL_OPERATION_MAKER_REQUESTS.name());
        DigitalOperationMakerRequest request = digitalOperationMakerRequestRepo.findById(id).orElseThrow();
        return mapToMakerRequestDTO(request);
    }

    @Override
    public MakerRequestDTO approveRequest(Long requestId) {
        securityUtil.checkActionAuthority(DigitalOperationActions.APPROVE_RETIAL_DIGITAL_OPIRATIONS_MAKER_REQUEST.name());

        DigitalOperationMakerRequest request = digitalOperationMakerRequestRepo.findById(requestId).orElseThrow();
        String actionStatus = "";
        try {
            if(!request.getStatus().equals(RequestStatus.PENDING.name())) {
                throw new IllegalStateException("This request status has been updated already !");
            }
            UserDTO currentUser = securityUtil.getCurrentUserDetails();
            String entity = request.getEntityType();
            if (entity.equals(EntityType.BENEFICIARY.name())) {
                handleBeneficiaryRelatedActions(request);
            }
            request.setStatus(RequestStatus.APPROVED.name());
            request.setCheckedAt(LocalDateTime.now());
            request.setCheckerId(currentUser.getUserId());
            request = digitalOperationMakerRequestRepo.save(request);
            actionStatus = ActionStatus.SUCCESS.name();
        } catch (IllegalStateException | IllegalArgumentException e) {
            actionStatus = ActionStatus.FAILED.name();
            throw e;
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

        DigitalOperationMakerRequest request = digitalOperationMakerRequestRepo.findById(requestId).orElseThrow();
        String actionStatus = "";
        try {
            if(!request.getStatus().equals(RequestStatus.PENDING.name())) {
                throw new IllegalStateException("This request status has been updated already !");
            }
            UserDTO currentUser = securityUtil.getCurrentUserDetails();
            request.setStatus(RequestStatus.REJECTED.name());
            request.setCheckerComment(comment);
            request.setCheckerId(currentUser.getUserId());
            request.setCheckedAt(LocalDateTime.now());
            request = digitalOperationMakerRequestRepo.save(request);
            actionStatus = ActionStatus.SUCCESS.name();
        } catch (IllegalStateException | IllegalArgumentException e) {
            actionStatus = ActionStatus.FAILED.name();
            throw e;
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

    private void handleBeneficiaryRelatedActions(DigitalOperationMakerRequest request) throws JsonProcessingException {
        String actionType = request.getAction();
        if (actionType.equals(ActionType.ADD.name())) {
            AddBeneficiaryRequest addRequest = objectMapper.readValue(request.getRequestData(), AddBeneficiaryRequest.class);
            clientService.addClientBeneficiary(addRequest.getClientId(), addRequest.getBeneficiaryId());
        } else if (actionType.equals(ActionType.DELETE.name())) {
            RemoveBeneficiaryRequest removeRequest = objectMapper.readValue(request.getRequestData(), RemoveBeneficiaryRequest.class);

            // remove from mw_beneficiaries
            beneficiaryService.deleteByClientNumber(removeRequest.getBeneficiaryId());

            // remove from mw_clienttransfers
            Long clientId = clientService.getGeneratedId(removeRequest.getClientId());
            Long beneId = beneficiaryService.getBeneficiaryIdByClientNumber(removeRequest.getBeneficiaryId());
            clientTransfersService.delete(clientId, beneId);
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

    private MakerRequestDTO mapToMakerRequestDTO(DigitalOperationMakerRequest request) {
        try {
            return makerRequestDTOMapper.mapMakerRequestToCheckerResponse(request);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}


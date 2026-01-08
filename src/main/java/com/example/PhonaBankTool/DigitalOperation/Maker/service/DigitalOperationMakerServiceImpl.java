package com.example.PhonaBankTool.DigitalOperation.Maker.service;

import com.example.PhonaBankTool.Audit.service.AdminAuditLogService;
import com.example.PhonaBankTool.Common.ActionType;
import com.example.PhonaBankTool.Common.EntityType;
import com.example.PhonaBankTool.Common.RequestStatus;
import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.DigitalOperation.Checker.mapper.MakerRequestDTOMapper;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.service.BeneficiaryService;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.service.ClientService;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.SubscriptionDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.AddClientSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.BaseSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.UpdateClientSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model.SubscriptionId;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.service.SubscriptionService;
import com.example.PhonaBankTool.DigitalOperation.DigitalOperationActions;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.DigitalOperationMakerRequestSearchCriteria;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.request.AddBeneficiaryRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.request.RemoveBeneficiaryRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.model.DigitalOperationMakerRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.repository.DigitalOperationMakerRequestRepo;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.Util.SecurityUtil;
import com.example.PhonaBankTool.Util.StringUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class DigitalOperationMakerServiceImpl implements DigitalOperationMakerService {

    private final DigitalOperationMakerRequestRepo digitalOperationMakerRequestRepo;
    private final SecurityUtil securityUtil;
    private final ObjectMapper objectMapper;
    private final AdminAuditLogService adminAuditLogService;
    private final ClientService clientService;
    private final BeneficiaryService beneficiaryService;
    private final SubscriptionService subscriptionService;
    private final MakerRequestDTOMapper makerRequestDTOMapper;

    public DigitalOperationMakerServiceImpl(DigitalOperationMakerRequestRepo digitalOperationMakerRequestRepo, SecurityUtil securityUtil, ObjectMapper objectMapper, AdminAuditLogService adminAuditLogService, ClientService clientService, BeneficiaryService beneficiaryService, SubscriptionService subscriptionService, MakerRequestDTOMapper makerRequestDTOMapper) {
        this.digitalOperationMakerRequestRepo = digitalOperationMakerRequestRepo;
        this.securityUtil = securityUtil;
        this.objectMapper = objectMapper;
        this.adminAuditLogService = adminAuditLogService;
        this.clientService = clientService;
        this.beneficiaryService = beneficiaryService;
        this.subscriptionService = subscriptionService;
        this.makerRequestDTOMapper = makerRequestDTOMapper;
    }

    @Override
    public Page<MakerRequestDTO> search(String query,
                                        Pageable pageable) {
        securityUtil.checkActionAuthority(DigitalOperationActions.VALIDATE_DIGITAL_OPERATION_MAKER_REQUESTS.name());
        return digitalOperationMakerRequestRepo.globalSearch(query, pageable).map(this::mapToMakerRequestDTO);
    }

    @Override
    @Transactional
    public MakerRequestDTO addBeneficiary(AddBeneficiaryRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(DigitalOperationActions.ADD_BENEFICIARY.name());
        String clientId = request.getClientId();
        String beneficiaryId = request.getBeneficiaryId();

        if (Objects.requireNonNull(clientId).isBlank()) {
            throw new IllegalArgumentException("ClientId can't be null or empty");
        }

        if (Objects.requireNonNull(beneficiaryId).isBlank()) {
            throw new IllegalArgumentException("BeneficiaryId can't be null or empty");
        }

        // assert that the bene exists in mw_client
        if (!clientService.isExistsByClientId(beneficiaryId)) {
            throw new UsernameNotFoundException("Beneficiary with id { " + request.getBeneficiaryId() + " } is not exists");
        }

        DigitalOperationMakerRequest addBeneficiaryRequest = generateRequest(
                EntityType.BENEFICIARY.name(),
                null,
                ActionType.ADD.name(),
                request,
                null
        );

        logAdminAction(addBeneficiaryRequest);
        return mapToMakerRequestDTO(digitalOperationMakerRequestRepo.save(addBeneficiaryRequest));
    }

    @Override
    public MakerRequestDTO removeBeneficiary(RemoveBeneficiaryRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(DigitalOperationActions.DELETE_BENEFICIARY.name());
        if (!beneficiaryService.isExistsByClientNumber(request.getBeneficiaryId())) {
            throw new NullPointerException("Beneficiary not found");
        }
        DigitalOperationMakerRequest removeBeneficiaryRequest = generateRequest(
                EntityType.BENEFICIARY.name(),
                request.getBeneficiaryId(),
                ActionType.DELETE.name(),
                request,
                null
        );

        logAdminAction(removeBeneficiaryRequest);
        return mapToMakerRequestDTO(digitalOperationMakerRequestRepo.save(removeBeneficiaryRequest));
    }

    @Override
    public SubscriptionDTO addClientSubscription(AddClientSubscriptionRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(DigitalOperationActions.ADD_SUBSCRIPTION.name());
        SubscriptionDTO subscriptionDTO = subscriptionService.addClientSubscription(request);
        logAdminAction(
                generateRequest(EntityType.SUBSCRIPTION.name(), null, ActionType.ADD.name(), request, null)
        );
        return subscriptionDTO;
    }

    @Override
    public SubscriptionDTO updateClientSubscription(UpdateClientSubscriptionRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(DigitalOperationActions.EDIT_SUBSCRIPTION.name());
        Long generatedClientId = clientService.getGeneratedId(request.getClientId());
        if(generatedClientId==null) {
            throw new UsernameNotFoundException("User not found");
        }
        SubscriptionDTO subscription = subscriptionService.getById(new SubscriptionId(generatedClientId, request.getServiceId()));
        if(subscription==null) {
            throw new NullPointerException("Subscription not found");
        }
        SubscriptionDTO subscriptionDTO = subscriptionService.updateClientSubscription(request);
        logAdminAction(
                generateRequest(EntityType.SUBSCRIPTION.name(), null, ActionType.EDIT.name(), request, subscription)
        );
        return subscriptionDTO;
    }

    @Override
    public void cancelSubscription(BaseSubscriptionRequest request) throws JsonProcessingException {
        securityUtil.checkActionAuthority(DigitalOperationActions.CANCEL_SUBSCRIPTION.name());
        Long generatedClientId = clientService.getGeneratedId(request.getClientId());
        if(generatedClientId==null) {
            throw new UsernameNotFoundException("User not found");
        }
        SubscriptionDTO subscription = subscriptionService.getById(new SubscriptionId(generatedClientId, request.getServiceId()));
        if(subscription==null) {
            throw new NullPointerException("Subscription not found");
        }
        subscriptionService.cancelClientSubscription(request);
        logAdminAction(
                generateRequest(EntityType.SUBSCRIPTION.name(), null, ActionType.DELETE.name(), request, subscription)
        );
    }


    private DigitalOperationMakerRequest generateRequest(String entityType,
                                                         String entityId,
                                                         String action,
                                                         Object requestData,
                                                         Object oldData) throws JsonProcessingException {
        DigitalOperationMakerRequest request = new DigitalOperationMakerRequest();
        String requestMap = objectMapper.writeValueAsString(requestData);
        String oldDataMap = objectMapper.writeValueAsString(oldData);
        UserDTO currentUser = securityUtil.getCurrentUserDetails();
        request.setEntityType(entityType);
        request.setEntityId(entityId);
        request.setAction(action);
        request.setRequestData(requestMap);
        request.setOldData(oldDataMap);
        request.setMakerId(currentUser.getUserId());
        request.setStatus(RequestStatus.PENDING.name());
        request.setCreatedAt(LocalDateTime.now());

        return request;
    }

    private void logAdminAction(DigitalOperationMakerRequest request) {
        UserDTO currentAdmin = securityUtil.getCurrentUserDetails();
        adminAuditLogService.logAction(
                currentAdmin.getId().toString(),
                request.getAction(),
                request.getEntityType(),
                StringUtil.getStringValue(request.getEntityId()),
                request.getStatus()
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

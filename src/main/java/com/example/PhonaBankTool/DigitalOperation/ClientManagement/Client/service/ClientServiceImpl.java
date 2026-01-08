package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.service;

import com.example.PhonaBankTool.Common.QueryUtil;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.dto.BeneficiaryDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.model.Beneficiary;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.repo.BeneficiaryRepo;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.service.BeneficiaryService;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientBeneficiariesResponse;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientBeneficiaryDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientSearchCriteria;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.mapper.ClientMapper;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.model.Client;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.repo.ClientRepo;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.repo.ClientTransfersRepo;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.service.ClientTransfersService;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.SubscriptionDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.mapper.SubscriptionMapper;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.repo.SubscriptionRepo;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.service.SubscriptionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClientServiceImpl implements ClientService {

    private final ClientRepo clientRepo;
    private final ClientMapper clientMapper;
    private final ClientTransfersRepo clientTransfersRepo;
    private final BeneficiaryRepo beneficiaryRepo;
    private final BeneficiaryService beneficiaryService;
    private final ClientTransfersService clientTransfersService;
    private final SubscriptionRepo subscriptionRepo;
    private final SubscriptionMapper subscriptionMapper;
    private final QueryUtil queryUtil;

    public ClientServiceImpl(ClientRepo clientRepo, ClientMapper clientMapper, ClientTransfersRepo clientTransfersRepo, BeneficiaryRepo beneficiaryRepo, BeneficiaryService beneficiaryService, ClientTransfersService clientTransfersService, SubscriptionRepo subscriptionRepo, SubscriptionMapper subscriptionMapper, QueryUtil queryUtil) {
        this.clientRepo = clientRepo;
        this.clientMapper = clientMapper;
        this.clientTransfersRepo = clientTransfersRepo;
        this.beneficiaryRepo = beneficiaryRepo;
        this.beneficiaryService = beneficiaryService;
        this.clientTransfersService = clientTransfersService;
        this.subscriptionRepo = subscriptionRepo;
        this.subscriptionMapper = subscriptionMapper;
        this.queryUtil = queryUtil;
    }

    @Override
    public ClientDTO create(ClientDTO dto) {
        Client entity = clientMapper.toEntity(dto);
        entity.setId(null);
        Client saved = clientRepo.save(entity);
        return clientMapper.toDto(saved);
    }

    @Override
    public ClientDTO update(ClientDTO dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("ID must not be null for update");
        }
        var name = dto.getName();
        if (name != null && !name.isEmpty()) {
            dto.setName(name);
        }
        var mobile = dto.getMobile();
        if (mobile != null && !mobile.isEmpty()) {
            dto.setMobile(dto.getMobile());
        }
        var birthDate = dto.getBirthdate();
        if (birthDate != null) {
            dto.setBirthdate(birthDate);
        }
        Client entity = clientMapper.toEntity(dto);
        Client saved = clientRepo.save(entity);
        return clientMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClientDTO> get(Long id) {
        return clientRepo.findById(id).map(clientMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        clientRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClientDTO> list(Pageable pageable) {
        return clientRepo.findAll(pageable).map(clientMapper::toDto);
    }

    @Override
    public Page<ClientDTO> search(ClientSearchCriteria criteria, Pageable pageable) {
        Page<ClientDTO> result = clientRepo.findAll(ClientSpecification.filter(criteria), pageable).map(clientMapper::toDto);
        if(result.getContent().isEmpty()){
            throw new NullPointerException("Client not found");
        }
        ClientDTO dto = result.getContent().get(0);
        Long clientId = dto.getId();
        if(!queryUtil.isClientHasSubscription(clientId)) {
            throw new NullPointerException("No data found for this client");
        }
        dto.setMail(queryUtil.getClientEmailByClientId(clientId));
        dto.setPinStatus(queryUtil.getPinStatusByClientId(clientId));
        dto.setSubscriptions(getActiveClientSubscriptions(dto.getId()));
        return new PageImpl<>(List.of(dto), pageable, 1);
    }

    @Override
    public List<ClientBeneficiaryDTO> getClientBeneficiaries(Long clientId) {

        //1- get beneficiary_id from client_transfers where id = (id = database id)
        List<Long> beneficiariesIds = clientTransfersRepo.getBeneficiariesById(clientId);

        //2- get client_number from mw_beneficiaries where id = beneficiary_id
        List<Beneficiary> beneficiaries = beneficiaryRepo.findAllById(beneficiariesIds);
        List<String> clientNumbers = beneficiaries.stream().map(Beneficiary::getClientNumber).toList();

        //3- get beneficiaries data
        List<Map<String, Object>> result = clientRepo.getBeneficiariesData(clientNumbers);
        return result.stream().map(
                b -> new ClientBeneficiaryDTO(
                        Objects.toString(b.get("ID")),
                        Objects.toString(b.get("NAME")),
                        Objects.toString(b.get("CLIENTID")))
                ).toList();
    }

    @Override
    public ClientBeneficiariesResponse getClientBeneficiariesData(String clientId) {
        ClientDTO client = findByClientId(clientId).orElseThrow();
        return new ClientBeneficiariesResponse(client.getName(), client.getClientId(), getClientBeneficiaries(client.getId()));
    }

    @Override
    @Transactional
    public void addClientBeneficiary(String clientId, String clientNumber) {

        // get client benefs ids
        ClientBeneficiariesResponse clientBeneficiaries = getClientBeneficiariesData(clientId);
        List<ClientBeneficiaryDTO> beneficiaryDTOSet = clientBeneficiaries.getBeneficiaries();

        if(beneficiaryDTOSet.size()>=5) {
            throw new IllegalArgumentException("This client has been reached the beneficiaries number limit");
        }

        // assert that this bene isn`t in this client benefs
        Set<String> beneIds = beneficiaryDTOSet.stream().map(ClientBeneficiaryDTO::getClientId).collect(Collectors.toSet());
        if(beneIds.contains(clientNumber)) {
            throw new IllegalArgumentException("This beneficiary is already linked to this user");
        }

        // save the bene to beneficiary table
        BeneficiaryDTO beneficiaryDTO = new BeneficiaryDTO(clientNumber);
        beneficiaryDTO = beneficiaryService.create(beneficiaryDTO);

        // insert into client_transfer(id, beneficiaryId)
        Long id = clientRepo.getGeneratedId(clientId);
        clientTransfersService.save(id, beneficiaryDTO.getId());
    }

    @Override
    public List<Object> getClientServices(String clientId) {
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClientDTO> findByClientId(String clientId) {
        Optional<ClientDTO> client = clientRepo.findByClientIdEquals(clientId).map(clientMapper::toDto);
        if (client.isPresent()) {
            ClientDTO dto = client.get();
            dto.setSubscriptions(getActiveClientSubscriptions(dto.getId()));
            client = Optional.of(dto);
        }
        return client;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClientDTO> findByMobile(String mobile) {
        return clientRepo.findByMobile(mobile).map(clientMapper::toDto);
    }

    @Override
    public Long getGeneratedId(String clientId) {
        return clientRepo.getGeneratedId(clientId);
    }

    @Override
    public boolean isExistsByClientId(String clientId) {
        return clientRepo.existsByClientId(clientId);
    }

    @Override
    public boolean isExistsById(Long id) {
        return clientRepo.existsById(id);
    }

    private Set<SubscriptionDTO> getActiveClientSubscriptions(Long clientId) {
        return subscriptionRepo.getByClient_IdAndStatus(clientId, true).stream().map(subscriptionMapper::toDto).collect(Collectors.toSet());
    }

}

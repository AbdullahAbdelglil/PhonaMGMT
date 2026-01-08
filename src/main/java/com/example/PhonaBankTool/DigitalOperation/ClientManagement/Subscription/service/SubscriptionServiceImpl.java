package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.service;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.model.Client;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.service.ClientService;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.model.PhService;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.SubscriptionDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.AddClientSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.BaseSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.UpdateClientSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.mapper.SubscriptionMapper;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model.Subscription;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model.SubscriptionId;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.repo.SubscriptionRepo;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.model.User;
import com.example.PhonaBankTool.Util.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepo subscriptionRepo;
    private final SubscriptionMapper subscriptionMapper;
    private final ClientService clientService;
    private final SecurityUtil securityUtil;

    public SubscriptionServiceImpl(SubscriptionRepo subscriptionRepo, SubscriptionMapper subscriptionMapper, ClientService clientService, SecurityUtil securityUtil) {
        this.subscriptionRepo = subscriptionRepo;
        this.subscriptionMapper = subscriptionMapper;
        this.clientService = clientService;
        this.securityUtil = securityUtil;
    }

    @Override
    public SubscriptionDTO getById(SubscriptionId id) {
        return subscriptionRepo.findById(id).map(subscriptionMapper::toDto).orElse(null);
    }

    @Override
    public Set<SubscriptionDTO> getActiveClientSubscriptions(Long clientId) {
        return subscriptionRepo.getByClient_IdAndStatus(clientId, true).stream().map(subscriptionMapper::toDto).collect(Collectors.toSet());
    }

    @Override
    public Page<SubscriptionDTO> getSubscriptionsMadeByUser(Long userId, Pageable pageable) {
        return subscriptionRepo.getByUserId(userId, pageable).map(subscriptionMapper::toDto);
    }

    @Override
    public SubscriptionDTO addClientSubscription(AddClientSubscriptionRequest request) {
        String clientId = request.getClientId();
        Long serviceId = request.getServiceId();

        // check if client exists
        if (!clientService.isExistsByClientId(clientId)) {
            throw new UsernameNotFoundException("Client not found");
        }

        Long generatedClientId = clientService.getGeneratedId(clientId);


        // check that this client doesn't subscribe this service
        if (isUserSubscribesService(generatedClientId, serviceId)) {
            throw new IllegalStateException("This client already subscribes this service");
        }

        SubscriptionId id = new SubscriptionId(generatedClientId, serviceId);
        Optional<Subscription> dbSubscription = subscriptionRepo.findById(id);
        Subscription subscription;
        if (dbSubscription.isPresent()) {
            subscription = dbSubscription.get();
            if (subscription.getStatus() == false) {
                subscription.setStatus(true);
            }
        } else {
            subscription = createSubscription(id, generatedClientId, serviceId);
        }
        subscription = subscriptionRepo.save(subscription);
        return subscriptionMapper.toDto(subscription);
    }

    private Subscription createSubscription(SubscriptionId id, Long clientId, Long serviceId) {
        Client client = new Client(clientId);
        PhService phService = new PhService(serviceId);
        UserDTO currentUser = securityUtil.getCurrentUserDetails();
        User user = new User(currentUser.getId());
        boolean locked = false;
        boolean active = true;
        boolean status = true;
        return new Subscription(id, user, client, phService, locked, active, status);
    }

    @Override
    public Page<SubscriptionDTO> getAllSubscriptionsByServiceId(Long serviceId, Pageable pageable) {
        return subscriptionRepo.getByPhService_Id(serviceId, pageable).map(subscriptionMapper::toDto);
    }

    @Override
    public SubscriptionDTO updateClientSubscription(UpdateClientSubscriptionRequest request) throws RuntimeException {
        String clientId = request.getClientId();
        Long serviceId = request.getServiceId();

        if (clientId == null || !clientService.isExistsByClientId(clientId)) {
            throw new UsernameNotFoundException("Client not found");
        }
        if (serviceId == null) {
            throw new IllegalArgumentException("No service selected");
        }

        Long generatedClientId = clientService.getGeneratedId(clientId);
        SubscriptionId id = new SubscriptionId(generatedClientId, serviceId);
        Subscription subscription = subscriptionRepo.findById(id).orElseThrow();
        if (request.getActive() != null) {
            subscription.setActiveInd(request.getActive());
        }
        if (request.getLock() != null) {
            subscription.setLockInd(request.getLock());
        }
        subscription = subscriptionRepo.save(subscription);
        return subscriptionMapper.toDto(subscription);
    }

    @Override
    public void updateAllStatus() {
        List<Subscription> subscriptions = subscriptionRepo.findAllByStatus(null);
        for(var s:subscriptions) {
            s.setStatus(Boolean.TRUE);
        }
        subscriptionRepo.saveAll(subscriptions);
    }

    @Override
    public void cancelClientSubscription(BaseSubscriptionRequest request) {
        String clientId = request.getClientId();
        Long serviceId = request.getServiceId();

        Long generatedClientId = clientService.getGeneratedId(clientId);
        SubscriptionId id = new SubscriptionId(generatedClientId, serviceId);


        if (clientId == null || !clientService.isExistsByClientId(clientId)) {
            throw new UsernameNotFoundException("Client not found");
        }
        if (serviceId == null) {
            throw new IllegalArgumentException("No service selected");
        }
        Subscription subscription = subscriptionRepo.findById(id).orElseThrow();

        subscription.setStatus(Boolean.FALSE);
        subscriptionRepo.save(subscription);
    }

    @Override
    public boolean isUserSubscribesService(Long clientId, Long serviceId) {
        return subscriptionRepo.existsByClient_IdAndPhService_IdAndStatus(clientId, serviceId, true);
    }

    @Override
    public void deleteByClientId(String clientId) {
        subscriptionRepo.deleteByClient_ClientId(clientId);
    }
}

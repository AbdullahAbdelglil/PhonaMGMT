package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.service;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.SubscriptionDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.AddClientSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.BaseSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.UpdateClientSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model.SubscriptionId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.Set;

public interface SubscriptionService {

    SubscriptionDTO getById(SubscriptionId id);

    Set<SubscriptionDTO> getActiveClientSubscriptions(Long clientId);

    Page<SubscriptionDTO> getSubscriptionsMadeByUser(Long userId, Pageable pageable);

    SubscriptionDTO addClientSubscription(AddClientSubscriptionRequest request);

    Page<SubscriptionDTO> getAllSubscriptionsByServiceId(Long serviceId, Pageable pageable);

    SubscriptionDTO updateClientSubscription(UpdateClientSubscriptionRequest request) throws RuntimeException;
    void updateAllStatus();
    void cancelClientSubscription(BaseSubscriptionRequest request);

    boolean isUserSubscribesService(Long clientId, Long serviceId);

    void deleteByClientId(String clientId);
}

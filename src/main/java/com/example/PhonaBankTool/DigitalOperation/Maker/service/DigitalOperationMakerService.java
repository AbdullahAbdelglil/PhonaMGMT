package com.example.PhonaBankTool.DigitalOperation.Maker.service;

import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.SubscriptionDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.AddClientSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.BaseSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.UpdateClientSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.DigitalOperationMakerRequestSearchCriteria;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.request.AddBeneficiaryRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.request.RemoveBeneficiaryRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.model.DigitalOperationMakerRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DigitalOperationMakerService {

    // search
    Page<MakerRequestDTO> search(String query, Pageable pageable);

    // Beneficiary-Related Actions
    MakerRequestDTO addBeneficiary(AddBeneficiaryRequest request) throws JsonProcessingException;
    MakerRequestDTO removeBeneficiary(RemoveBeneficiaryRequest request) throws JsonProcessingException;

    // Subscription-Related Actions
    SubscriptionDTO addClientSubscription(AddClientSubscriptionRequest request) throws JsonProcessingException;
    SubscriptionDTO updateClientSubscription(UpdateClientSubscriptionRequest request) throws JsonProcessingException;
    void cancelSubscription(BaseSubscriptionRequest request) throws JsonProcessingException;
}

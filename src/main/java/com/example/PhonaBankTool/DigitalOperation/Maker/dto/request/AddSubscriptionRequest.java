package com.example.PhonaBankTool.DigitalOperation.Maker.dto.request;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientBeneficiaryDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientDTO;

import java.util.Set;

public class AddSubscriptionRequest {
    private ClientDTO client;
    private Set<ClientBeneficiaryDTO> beneficiaries;
    private Long serviceId;

    public ClientDTO getClient() {
        return client;
    }

    public void setClient(ClientDTO client) {
        this.client = client;
    }

    public Set<ClientBeneficiaryDTO> getBeneficiaries() {
        return beneficiaries;
    }

    public void setBeneficiaries(Set<ClientBeneficiaryDTO> beneficiaries) {
        this.beneficiaries = beneficiaries;
    }

    public Long getServiceId() {
        return serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }
}

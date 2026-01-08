package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto;

import java.util.List;
import java.util.Set;

public class ClientBeneficiariesResponse {
    private String customerName;
    private String customerId;
    private List<ClientBeneficiaryDTO> beneficiaries;

    public ClientBeneficiariesResponse(String customerName, String customerId, List<ClientBeneficiaryDTO> beneficiaries) {
        this.customerName = customerName;
        this.customerId = customerId;
        this.beneficiaries = beneficiaries;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public List<ClientBeneficiaryDTO> getBeneficiaries() {
        return beneficiaries;
    }

    public void setBeneficiaries(List<ClientBeneficiaryDTO> beneficiaries) {
        this.beneficiaries = beneficiaries;
    }
}

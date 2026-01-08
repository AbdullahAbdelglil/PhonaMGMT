package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.dto;

public class BeneficiaryDTO {
    private Long id;
    private String clientNumber;
    private Long clientId;

    public BeneficiaryDTO(String clientNumber) {
        this.clientNumber = clientNumber;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClientNumber() {
        return clientNumber;
    }

    public void setClientNumber(String clientNumber) {
        this.clientNumber = clientNumber;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }
}

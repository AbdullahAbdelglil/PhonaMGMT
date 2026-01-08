package com.example.PhonaBankTool.DigitalOperation.Maker.dto.request;

import jakarta.validation.constraints.NotBlank;

public class AddBeneficiaryRequest {

    @NotBlank(message = "Please enter the client name")
    private String beneficiaryName;

    @NotBlank(message = "Please enter the client id")
    private String beneficiaryId;

    private String clientId;

    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    public String getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(String beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }
}

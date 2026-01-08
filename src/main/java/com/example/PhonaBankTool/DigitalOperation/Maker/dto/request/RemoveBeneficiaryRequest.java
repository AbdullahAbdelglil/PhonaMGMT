package com.example.PhonaBankTool.DigitalOperation.Maker.dto.request;

public class RemoveBeneficiaryRequest {

    private String clientId;

    private String beneficiaryId;

    public RemoveBeneficiaryRequest() {
    }

    public RemoveBeneficiaryRequest(String clientId, String beneficiaryId) {
        this.clientId = clientId;
        this.beneficiaryId = beneficiaryId;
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

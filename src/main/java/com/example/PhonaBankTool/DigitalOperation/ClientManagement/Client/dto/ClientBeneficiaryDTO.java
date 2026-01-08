package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto;

public class ClientBeneficiaryDTO {
    private String id;
    private String clientName;
    private String clientId;

    public ClientBeneficiaryDTO(String id, String clientName, String clientId) {
        this.id = id;
        this.clientName = clientName;
        this.clientId = clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}

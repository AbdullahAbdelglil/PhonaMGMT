package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto;

public class ClientSearchCriteria {

    private String clientId;
    private String subscriptionId;

    public ClientSearchCriteria(String clientId, String subscriptionId) {
        this.clientId = clientId;
        this.subscriptionId = subscriptionId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(String subscriptionId) {
        this.subscriptionId = subscriptionId;
    }
}

package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request;

import jakarta.validation.constraints.NotNull;

public class BaseSubscriptionRequest {

    @NotNull
    private String clientId;

    @NotNull
    private Long serviceId;

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public Long getServiceId() {
        return serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }
}

package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;


@Embeddable
public class SubscriptionId {

    @Column(name="CLIENT_ID")
    private Long clientId;

    @Column(name="SERVICE_ID")
    private Long serviceId;

    public SubscriptionId() {
    }

    public SubscriptionId(Long clientId, Long serviceId) {
        this.clientId = clientId;
        this.serviceId = serviceId;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public Long getServiceId() {
        return serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }
}

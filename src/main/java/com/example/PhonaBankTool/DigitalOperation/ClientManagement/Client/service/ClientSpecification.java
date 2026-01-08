package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.service;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientSearchCriteria;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.model.Client;
import org.springframework.data.jpa.domain.Specification;

public class ClientSpecification {
    public static Specification<Client> filter(ClientSearchCriteria c) {
        return Specification.allOf(clientIdEquals(c.getClientId()))
                .and(subscriptionIdEquals(c.getSubscriptionId()));
    }

    private static Specification<Client> clientIdEquals(String clientId) {
        return (root, query, cb) ->
                (clientId == null || clientId.isBlank()) ? null :
                        cb.equal(cb.lower(root.get("clientId")), clientId.toLowerCase());
    }

    private static Specification<Client> subscriptionIdEquals(String subscriptionId) {
        return (root, query, cb) ->
                (subscriptionId == null || subscriptionId.isBlank()) ? null :
                        cb.equal(cb.lower(root.get("subscriptionId")), subscriptionId.toLowerCase());
    }
}

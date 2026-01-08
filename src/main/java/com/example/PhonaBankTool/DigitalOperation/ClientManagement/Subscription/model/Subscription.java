package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.model.Client;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.model.PhService;
import com.example.PhonaBankTool.UserAccess.UserManagement.model.User;
import jakarta.persistence.*;

import java.sql.Date;
import java.time.LocalDate;


@Entity
@Table(name = "MW_SUBSCRIPTION")
public class Subscription {

    @EmbeddedId
    private SubscriptionId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("clientId")
    @JoinColumn(name = "CLIENT_ID")
    private Client client;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("serviceId")
    @JoinColumn(name = "SERVICE_ID")
    private PhService phService;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID")
    private User user;

    @Column(name = "LOCKIND")
    private Boolean lockInd;

    @Column(name = "SUBSCRIPTION_DATE")
    private Date date;

    @Column(name = "ACTIVEIND")
    private Boolean activeInd;

    @Column(name = "STATUS")
    private Boolean status;

    public Subscription() {
    }

    public Subscription(SubscriptionId id) {
        this.id = id;
    }

    public Subscription(SubscriptionId id, User user, Client client, PhService service, Boolean lockInd, Boolean activeInd, Boolean status) {
        this.id = id;
        this.user = user;
        this.client = client;
        this.phService = service;
        this.lockInd = lockInd;
        this.activeInd = activeInd;
        this.status = status;
    }



    public SubscriptionId getId() {
        return id;
    }

    public void setId(SubscriptionId id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Boolean getLockInd() {
        return lockInd;
    }

    public void setLockInd(Boolean lockInd) {
        this.lockInd = lockInd;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public Boolean getActiveInd() {
        return activeInd;
    }

    public void setActiveInd(Boolean activeInd) {
        this.activeInd = activeInd;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public PhService getService() {
        return phService;
    }

    public void setService(PhService phService) {
        this.phService = phService;
    }

    @PrePersist
    private void onPersist() {
        this.date = Date.valueOf(LocalDate.now());
    }
}

package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.dto.PhServiceDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model.SubscriptionId;

import java.sql.Date;

public class SubscriptionDTO {

    private SubscriptionId id;

    private PhServiceDTO service;

    private Boolean lockInd;

    private Date date;

    private Boolean activeInd;

    private Boolean status;

    public SubscriptionDTO() {
    }

    public SubscriptionDTO(SubscriptionId id, PhServiceDTO service, Boolean lockInd, Date date, Boolean activeInd, Boolean status) {
        this.id = id;
        this.service = service;
        this.lockInd = lockInd;
        this.date = date;
        this.activeInd = activeInd;
        this.status = status;
    }

    public SubscriptionId getId() {
        return id;
    }

    public void setId(SubscriptionId id) {
        this.id = id;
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

    public PhServiceDTO getService() {
        return service;
    }

    public void setService(PhServiceDTO service) {
        this.service = service;
    }
}

package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request;


public class UpdateClientSubscriptionRequest extends BaseSubscriptionRequest {

    private Boolean active;
    private Boolean lock;
    private Boolean status;

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Boolean getLock() {
        return lock;
    }

    public void setLock(Boolean lock) {
        this.lock = lock;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }
}

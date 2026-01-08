package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto;

import com.example.PhonaBankTool.DeltaSynch.dto.DeltaCustomerDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.SubscriptionDTO;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class ClientDTO {
    private Long id;
    private String clientId;
    private String name;
    private String mobile;
    private String pinStatus;
    private String telephone;
    private List<String> mail;
    private String type;
    private Boolean counter;
    private Boolean staff;
    private String branchCode;
    private Date birthdate;
    private String subscriptionId;
    private LocalDateTime mwDate;
    private Set<SubscriptionDTO> subscriptions;

    public ClientDTO() {
    }

    public ClientDTO(DeltaCustomerDTO customerDTO) {
        this.id = Long.parseLong(customerDTO.getID());
        this.clientId = customerDTO.getCustomerID();
        this.name = customerDTO.getName();
        this.mobile = customerDTO.getMobileNum();
        this.telephone = customerDTO.getTelephoneNum();
        this.type = customerDTO.getType();
        this.staff = customerDTO.getStaffFlag();
        this.branchCode = Objects.toString(customerDTO.getBranchCode(), "");
        this.birthdate = customerDTO.getBirthDate();
        this.subscriptionId = customerDTO.getSubscriptionID();
    }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public List<String> getMail() {
        return mail;
    }

    public void setMail(List<String> mail) {
        this.mail = mail;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Boolean getCounter() {
        return counter;
    }

    public void setCounter(Boolean counter) {
        this.counter = counter;
    }

    public Boolean getStaff() {
        return staff;
    }

    public void setStaff(Boolean staff) {
        this.staff = staff;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public Date getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(Date birthdate) {
        this.birthdate = birthdate;
    }

    public String getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(String subscriptionId) {
        this.subscriptionId = subscriptionId;
    }

    public LocalDateTime getMwDate() {
        return mwDate;
    }

    public void setMwDate(LocalDateTime mwDate) {
        this.mwDate = mwDate;
    }


    public Set<SubscriptionDTO> getSubscriptions() {
        return subscriptions;
    }

    public void setSubscriptions(Set<SubscriptionDTO> subscriptions) {
        this.subscriptions = subscriptions;
    }

    public String getPinStatus() {
        return pinStatus;
    }

    public void setPinStatus(String pinStatus) {
        this.pinStatus = pinStatus;
    }
}

package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.model;

import com.example.PhonaBankTool.DeltaSynch.dto.DeltaCustomerDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model.Subscription;
import jakarta.persistence.*;
import java.sql.Date;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name= "MW_CLIENT")
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "client_seq")
    @SequenceGenerator(name = "client_seq", sequenceName = "MW_SEQ_CLIENT", allocationSize = 1)
    private Long id;

    @Column(name = "CLIENTID")
    private String clientId;

    @Column(name = "NAME")
    private String name;

    @Column(name = "PIN")
    private String pin;

    @Column(name = "MW_PIN")
    private String mwPin;

    @Column(name = "MOBILE")
    private String mobile;

    @Column(name = "TELEPHONE")
    private String telephone;

    @Column(name = "TYPE")
    private String type;

    @Column(name = "COUNTER")
    private Boolean counter;

    @Column(name = "STAFF")
    private Boolean staff;

    @Column(name = "BRANCHCODE")
    private String branchCode;

    @Column(name = "BIRTHDATE")
    private Date birthdate;

    @Column(name = "SUBSCRIPTION_ID")
    private String subscriptionId;

    @OneToMany(mappedBy = "client", fetch = FetchType.LAZY)
    private Set<Subscription> subscriptions;

    public Client() {
    }

    public Client(Long id) {
        this.id = id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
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

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public String getMwPin() {
        return mwPin;
    }

    public void setMwPin(String mwPin) {
        this.mwPin = mwPin;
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

    public Set<Subscription> getSubscriptions() {
        return subscriptions;
    }

    public void setSubscriptions(Set<Subscription> subscriptions) {
        this.subscriptions = subscriptions;
    }

}

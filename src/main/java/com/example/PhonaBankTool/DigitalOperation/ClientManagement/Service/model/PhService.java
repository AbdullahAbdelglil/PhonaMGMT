package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.model;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model.Subscription;
import jakarta.persistence.*;

import java.util.Set;

@Entity
@Table(name = "MW_SERVICE")
public class PhService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name= "NAME")
    private String name;

    @Column(name= "CODE")
    private String code;

    @OneToMany(mappedBy = "phService")
    private Set<Subscription> subscriptions;

    public PhService() {
    }

    public PhService(Long id) {
        this.id = id;
    }

    public PhService(Long id, String name, String code) {
        this.id = id;
        this.name = name;
        this.code = code;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Set<Subscription> getSubscriptions() {
        return subscriptions;
    }

    public void setSubscriptions(Set<Subscription> subscriptions) {
        this.subscriptions = subscriptions;
    }
}

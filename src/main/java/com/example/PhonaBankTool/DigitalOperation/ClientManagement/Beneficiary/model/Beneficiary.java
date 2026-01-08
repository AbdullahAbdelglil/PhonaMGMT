package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.model;

import jakarta.persistence.*;


@Entity
@Table(name = "MW_BENEFICIARIES")
public class Beneficiary {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "bene_seq")
    @SequenceGenerator(name = "bene_seq", sequenceName = "MW_SEQ_BENEFICIARIES", allocationSize = 1)
    private Long id;

    @Column(name="CLIENT_NUMBER")
    private String clientNumber;


    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getClientNumber() {
        return clientNumber;
    }

    public void setClientNumber(String clientNumber) {
        this.clientNumber = clientNumber;
    }
    
}

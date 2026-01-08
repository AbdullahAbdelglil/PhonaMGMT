package com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public class ClientTransferId implements Serializable {
    @Column(name = "ID")
    private Long id;

    @Column(name = "BENEFICIARYID")
    private Long beneficiaryId;

    public ClientTransferId() {
    }

    public ClientTransferId(Long id, Long beneficiaryId) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(Long beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }
}

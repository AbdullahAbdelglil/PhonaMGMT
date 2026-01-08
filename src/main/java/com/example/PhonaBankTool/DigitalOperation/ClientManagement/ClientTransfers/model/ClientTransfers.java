package com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.model;

import jakarta.persistence.*;

@Entity
@Table(name = "MW_CLIENTTRANSFERS")
public class ClientTransfers {

    @EmbeddedId
    private ClientTransferId clientTransferId;

    public ClientTransfers() {
    }

    public ClientTransfers(ClientTransferId clientTransferId) {
        this.clientTransferId = clientTransferId;
    }

    public ClientTransferId getClientTransferId() {
        return clientTransferId;
    }

    public void setClientTransferId(ClientTransferId clientTransferId) {
        this.clientTransferId = clientTransferId;
    }
}

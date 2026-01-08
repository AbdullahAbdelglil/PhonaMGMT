package com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.service;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.model.ClientTransferId;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.model.ClientTransfers;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.repo.ClientTransfersRepo;
import org.springframework.stereotype.Service;

@Service
public class ClientTransfersService {

    private final ClientTransfersRepo clientTransfersRepo;

    public ClientTransfersService(ClientTransfersRepo clientTransfersRepo) {
        this.clientTransfersRepo = clientTransfersRepo;
    }

    public ClientTransfers save(Long clientId, Long beneficiaryId) {
        ClientTransferId id = new ClientTransferId(clientId, beneficiaryId);
        ClientTransfers clientTransfers = new ClientTransfers(id);
        return clientTransfersRepo.save(clientTransfers);
    }

    public void delete(Long clientId, Long beneficiaryId) {
        ClientTransferId id = new ClientTransferId(clientId, beneficiaryId);
        clientTransfersRepo.deleteById(id);
    }
}

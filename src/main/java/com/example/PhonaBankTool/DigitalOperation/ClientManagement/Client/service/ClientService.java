package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.service;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.dto.BeneficiaryDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientBeneficiariesResponse;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientBeneficiaryDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientSearchCriteria;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.request.AddBeneficiaryRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ClientService {
    ClientDTO create(ClientDTO dto);
    ClientDTO update(ClientDTO dto);
    Optional<ClientDTO> get(Long id);
    void delete(Long id);
    Page<ClientDTO> list(Pageable pageable);
    List<ClientBeneficiaryDTO> getClientBeneficiaries(Long clientId);
    ClientBeneficiariesResponse getClientBeneficiariesData(String clientId);
    void addClientBeneficiary(String clientId, String beneficiaryId);
    List<Object> getClientServices(String clientId);

    Page<ClientDTO> search(ClientSearchCriteria criteria, Pageable pageable);

    Optional<ClientDTO> findByClientId(String clientId);
    Optional<ClientDTO> findByMobile(String mobile);
    Long getGeneratedId(String clientId);

    boolean isExistsByClientId(String clientId);
    boolean isExistsById(Long id);
}

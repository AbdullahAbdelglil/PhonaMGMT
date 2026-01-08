package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.service;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.dto.BeneficiaryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface BeneficiaryService {
    BeneficiaryDTO create(BeneficiaryDTO dto);
    BeneficiaryDTO update(BeneficiaryDTO dto);
    Optional<BeneficiaryDTO> getById(Long id);
    void delete(Long id);
    Page<BeneficiaryDTO> list(Pageable pageable);
    Optional<BeneficiaryDTO> findByClientNumber(String clientNumber);
    boolean isExistsById(Long id);
    boolean isExistsByClientNumber(String clientNumber);
    Long getBeneficiaryIdByClientNumber(String clientNumber);
    void deleteByClientNumber(String clientNumber);
}

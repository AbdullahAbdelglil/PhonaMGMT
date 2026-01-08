package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.service;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.dto.BeneficiaryDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.mapper.BeneficiaryMapper;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.model.Beneficiary;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.repo.BeneficiaryRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class BeneficiaryServiceImpl implements BeneficiaryService {

    private final BeneficiaryRepo beneficiaryRepo;
    private final BeneficiaryMapper beneficiaryMapper;

    public BeneficiaryServiceImpl(BeneficiaryRepo beneficiaryRepo, BeneficiaryMapper beneficiaryMapper) {
        this.beneficiaryRepo = beneficiaryRepo;
        this.beneficiaryMapper = beneficiaryMapper;
    }

    @Override
    public BeneficiaryDTO create(BeneficiaryDTO dto) {
        Beneficiary entity = beneficiaryMapper.toEntity(dto);
        entity = beneficiaryRepo.save(entity);
        return beneficiaryMapper.toDto(entity);
    }

    @Override
    public BeneficiaryDTO update(BeneficiaryDTO dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("ID must not be null for update");
        }
        Beneficiary entity = beneficiaryMapper.toEntity(dto);
        Beneficiary saved = beneficiaryRepo.save(entity);
        return beneficiaryMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BeneficiaryDTO> getById(Long id) {
        return beneficiaryRepo.findById(id).map(beneficiaryMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        beneficiaryRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BeneficiaryDTO> list(Pageable pageable) {
        return beneficiaryRepo.findAll(pageable).map(beneficiaryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BeneficiaryDTO> findByClientNumber(String clientNumber) {
        return beneficiaryRepo.findByClientNumber(clientNumber).map(beneficiaryMapper::toDto);
    }

    @Override
    public boolean isExistsById(Long id) {
        return beneficiaryRepo.existsById(id);
    }

    @Override
    public boolean isExistsByClientNumber(String clientNumber) {
        return beneficiaryRepo.existsByClientNumber(clientNumber);
    }

    @Override
    public Long getBeneficiaryIdByClientNumber(String clientNumber) {
        return beneficiaryRepo.getGeneratedIdByClientNumber(clientNumber);
    }

    @Override
    public void deleteByClientNumber(String clientNumber) {
        beneficiaryRepo.deleteByClientNumber(clientNumber);
    }
}

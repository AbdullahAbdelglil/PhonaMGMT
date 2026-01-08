package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.repo;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.model.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BeneficiaryRepo extends JpaRepository<Beneficiary, Long> {
    Optional<Beneficiary> findByClientNumber(String clientNumber);

    @Query(value="SELECT MAX(ID) FROM MW_BENEFICIARIES", nativeQuery = true)
    Long getMaxId();

    @Query(value="SELECT ID FROM MW_BENEFICIARIES WHERE CLIENT_NUMBER = :clientNumber", nativeQuery = true)
    Long getGeneratedIdByClientNumber(@Param("clientNumber") String clientNumber);

    void deleteByClientNumber(String clientNumber);

    boolean existsByClientNumber(String clientNumber);
}

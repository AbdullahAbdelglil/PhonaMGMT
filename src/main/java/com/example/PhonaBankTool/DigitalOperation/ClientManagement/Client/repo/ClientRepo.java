package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.repo;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ClientRepo extends JpaRepository<Client, Long>, JpaSpecificationExecutor<Client> {
    Optional<Client> findByClientIdEquals(String clientId);

    Optional<Client> findBySubscriptionId(String subscriptionId);

    Optional<Client> findByMobile(String mobile);

    @Query(value = "SELECT ID FROM MW_CLIENT WHERE CLIENTID =:clientId", nativeQuery = true)
    Long getGeneratedId(@Param("clientId") String clientId);

    @Query(value = "SELECT ID, NAME, CLIENTID FROM MW_CLIENT WHERE CLIENTID IN :ids", nativeQuery = true)
    List<Map<String, Object>> getBeneficiariesData(@Param("ids") List<String> ids);

    boolean existsByClientId(String clientId);
}

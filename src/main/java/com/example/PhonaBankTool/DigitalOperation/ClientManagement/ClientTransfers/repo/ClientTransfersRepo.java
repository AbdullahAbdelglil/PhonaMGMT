package com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.repo;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.model.ClientTransferId;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.ClientTransfers.model.ClientTransfers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientTransfersRepo extends JpaRepository<ClientTransfers, ClientTransferId> {

    @Query(value = "SELECT BENEFICIARYID FROM MW_CLIENTTRANSFERS WHERE ID =:id", nativeQuery = true)
    List<Long> getBeneficiariesById(@Param("id") Long id);

    @Query(value = "DELETE FROM MW_CLIENTTRANSFERS WHERE ID =:id", nativeQuery = true)
    void deleteById(@Param("id") Long id);
}

package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.repo;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model.Subscription;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model.SubscriptionId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionRepo extends JpaRepository<Subscription, SubscriptionId> {
    List<Subscription> getByClient_IdAndStatus(Long clientId, boolean status);
    Page<Subscription> getByPhService_Id(Long serviceId, Pageable pageable);
    @Query("SELECT s FROM Subscription s WHERE s.user.id=:userId")
    Page<Subscription> getByUserId(@Param("userId") Long userId, Pageable pageable);
    boolean existsByClient_IdAndPhService_IdAndStatus(Long clientId, Long serviceId, boolean status);
    List<Subscription> findAllByStatus(Boolean status);

    void deleteByClient_ClientId(String clientId);
}

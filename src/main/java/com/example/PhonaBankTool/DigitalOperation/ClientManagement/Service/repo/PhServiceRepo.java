package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.repo;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.model.PhService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PhServiceRepo extends JpaRepository<PhService, Long> {
}

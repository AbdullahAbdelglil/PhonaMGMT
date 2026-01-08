package com.example.PhonaBankTool.Common.repo;

import com.example.PhonaBankTool.Common.model.SystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SystemConfigRepo extends JpaRepository<SystemConfig, Long> {
    Optional<SystemConfig> findByKey(String key);
    String getValueByKey(String key);
}

package com.example.PhonaBankTool.Audit.repository;

import com.example.PhonaBankTool.Audit.model.MWLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MWLogRepo extends JpaRepository<MWLog, Long> {
}

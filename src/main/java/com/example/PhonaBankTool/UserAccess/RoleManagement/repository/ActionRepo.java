package com.example.PhonaBankTool.UserAccess.RoleManagement.repository;

import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Action;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActionRepo extends JpaRepository<Action, Long> {
}

package com.example.PhonaBankTool.UserAccess.RoleManagement.repository;

import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepo extends JpaRepository<Role, Long> {
    boolean existsByCode(String code);
    Page<Role> findAllByOrderByCreatedAt(Pageable pageable);
}
